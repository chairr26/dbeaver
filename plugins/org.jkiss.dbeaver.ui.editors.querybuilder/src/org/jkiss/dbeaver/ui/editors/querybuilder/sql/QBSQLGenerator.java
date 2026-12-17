/*
 * DBeaver - Universal Database Manager
 * Copyright (C) 2010-2026 DBeaver Corp and others
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jkiss.dbeaver.ui.editors.querybuilder.sql;

import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.model.DBPEvaluationContext;
import org.jkiss.dbeaver.model.DBUtils;
import org.jkiss.dbeaver.model.sql.SQLDialect;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.*;
import org.jkiss.utils.CommonUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Turns a {@link QBQueryModel} into formatted, dialect-aware SQL text.
 * This is a pure function of the model - it never touches the UI or the
 * network, which keeps it trivially unit-testable.
 */
public class QBSQLGenerator {

    private QBSQLGenerator() {
    }

    @NotNull
    public static String generate(@NotNull QBQueryModel model) {
        if (model.getTables().isEmpty()) {
            return "-- Drag one or more tables onto the canvas to start building a query";
        }
        SQLDialect dialect = model.getDataSource().getSQLDialect();
        StringBuilder sql = new StringBuilder();

        boolean hasAggregates = model.getTables().stream()
            .flatMap(t -> t.getCheckedColumns().stream())
            .anyMatch(c -> c.getAggregateFunction() != QBAggregateFunction.NONE);

        appendSelect(sql, model, hasAggregates);
        appendFrom(sql, model);
        appendWhere(sql, model);
        if (hasAggregates) {
            appendGroupBy(sql, model);
        }
        appendOrderBy(sql, model);
        appendLimit(sql, model, dialect);

        return sql.toString();
    }

    private static void appendSelect(StringBuilder sql, QBQueryModel model, boolean hasAggregates) {
        sql.append("SELECT ");
        if (model.isDistinct()) {
            sql.append("DISTINCT ");
        }
        List<String> items = new ArrayList<>();
        for (QBTable table : model.getTables()) {
            for (QBColumn column : table.getCheckedColumns()) {
                items.add(renderSelectItem(table, column));
            }
        }
        if (items.isEmpty()) {
            // Nothing checked yet - fall back to a sane preview instead of invalid "SELECT FROM ..."
            for (QBTable table : model.getTables()) {
                items.add(table.getAliasOrName() + ".*");
            }
        }
        sql.append("\n    ").append(String.join(",\n    ", items));
    }

    private static String renderSelectItem(QBTable table, QBColumn column) {
        String colRef = table.getAliasOrName() + "." + column.getName();
        String expr;
        QBAggregateFunction fn = column.getAggregateFunction();
        if (fn == QBAggregateFunction.NONE) {
            expr = colRef;
        } else if (fn == QBAggregateFunction.COUNT_DISTINCT) {
            expr = "COUNT(DISTINCT " + colRef + ")";
        } else {
            expr = fn.getSqlKeyword() + "(" + colRef + ")";
        }
        if (!CommonUtils.isEmpty(column.getOutputAlias())) {
            expr += " AS " + column.getOutputAlias();
        }
        return expr;
    }

    /**
     * Writes FROM plus all JOIN clauses. Joins are emitted in a connected order
     * starting from the first table: each JOIN must bring in a table that is
     * not in the query yet, otherwise the database rejects it ("table specified
     * more than once"). A join drawn in the "wrong" direction is simply turned
     * around (LEFT becomes RIGHT and vice versa so the meaning stays the same),
     * and extra joins between tables that are already present become additional
     * AND conditions of the JOIN that brought the later table in.
     */
    private static void appendFrom(StringBuilder sql, QBQueryModel model) {
        List<QBTable> tables = model.getTables();
        QBTable first = tables.getFirst();
        sql.append("\nFROM ").append(tableRef(first));

        Set<QBTable> emitted = new LinkedHashSet<>();
        emitted.add(first);
        List<QBJoin> pending = new ArrayList<>(model.getJoins());

        while (emitted.size() < tables.size()) {
            QBJoin next = null;
            for (QBJoin join : pending) {
                if (emitted.contains(join.getSourceTable()) != emitted.contains(join.getTargetTable())) {
                    next = join;
                    break;
                }
            }
            if (next == null) {
                // Nothing connects the remaining tables to the ones already in the
                // query: add the next one as an explicit CROSS JOIN (same result
                // as a comma, but safe to mix with the JOIN syntax around it).
                // The editor shows a warning about this.
                for (QBTable table : tables) {
                    if (!emitted.contains(table)) {
                        sql.append("\n    CROSS JOIN ").append(tableRef(table));
                        emitted.add(table);
                        break;
                    }
                }
                continue;
            }
            pending.remove(next);
            boolean reversed = emitted.contains(next.getTargetTable());
            QBTable added = reversed ? next.getSourceTable() : next.getTargetTable();
            QBJoinType joinType = reversed ? mirror(next.getJoinType()) : next.getJoinType();

            sql.append("\n    ").append(joinType.getSqlKeyword()).append(" ").append(tableRef(added));
            emitted.add(added);
            if (!joinType.supportsCondition()) {
                continue;
            }
            sql.append(" ON ").append(next.getConditionText());
            // other joins between the new table and tables already present
            for (Iterator<QBJoin> it = pending.iterator(); it.hasNext(); ) {
                QBJoin extra = it.next();
                if (emitted.contains(extra.getSourceTable()) && emitted.contains(extra.getTargetTable())
                    && (extra.getSourceTable() == added || extra.getTargetTable() == added)
                    && extra.getJoinType().supportsCondition()) {
                    sql.append(" AND ").append(extra.getConditionText());
                    it.remove();
                }
            }
        }
    }

    @NotNull
    private static QBJoinType mirror(@NotNull QBJoinType type) {
        return switch (type) {
            case LEFT -> QBJoinType.RIGHT;
            case LEFT_OUTER -> QBJoinType.RIGHT_OUTER;
            case RIGHT -> QBJoinType.LEFT;
            case RIGHT_OUTER -> QBJoinType.LEFT_OUTER;
            default -> type;
        };
    }

    private static String tableRef(QBTable table) {
        String fullName = DBUtils.getObjectFullName(table.getEntity(), DBPEvaluationContext.DML);
        if (table.getAliasOrName().equalsIgnoreCase(table.getEntity().getName())) {
            return fullName;
        }
        return fullName + " " + table.getAliasOrName();
    }

    private static void appendWhere(StringBuilder sql, QBQueryModel model) {
        List<QBCondition> conditions = model.getConditions();
        if (conditions.isEmpty()) {
            return;
        }
        sql.append("\nWHERE");
        boolean first = true;
        for (QBCondition c : conditions) {
            sql.append("\n    ");
            if (!first) {
                sql.append(c.getConjunction().name()).append(" ");
            }
            first = false;
            sql.append(renderCondition(c));
        }
    }

    private static String renderCondition(QBCondition c) {
        String colRef = c.getColumn().getTable().getAliasOrName() + "." + c.getColumn().getName();
        QBConditionOperator op = c.getOperator();
        if (!op.needsValue()) {
            return colRef + " " + op.getSqlKeyword();
        }
        if (op == QBConditionOperator.BETWEEN) {
            return colRef + " BETWEEN " + renderValue(c, c.getValue()) + " AND " + renderValue(c, c.getValue2());
        }
        if (op == QBConditionOperator.IN || op == QBConditionOperator.NOT_IN) {
            return colRef + " " + op.getSqlKeyword() + " (" + CommonUtils.notEmpty(c.getValue()) + ")";
        }
        return colRef + " " + op.getSqlKeyword() + " " + renderValue(c, c.getValue());
    }

    private static String renderValue(QBCondition c, String rawValue) {
        if (c.isValueIsExpression() || rawValue == null) {
            return CommonUtils.notEmpty(rawValue);
        }
        // Naive literal quoting: numeric values are left bare, everything else is
        // quoted as a string. A follow-up iteration should consult the column's
        // DBSTypedObject#getDataKind() instead of guessing from the text.
        if (rawValue.matches("-?\\d+(\\.\\d+)?")) {
            return rawValue;
        }
        return "'" + rawValue.replace("'", "''") + "'";
    }

    private static void appendGroupBy(StringBuilder sql, QBQueryModel model) {
        List<String> plain = new ArrayList<>();
        for (QBTable table : model.getTables()) {
            for (QBColumn column : table.getCheckedColumns()) {
                if (column.getAggregateFunction() == QBAggregateFunction.NONE) {
                    plain.add(table.getAliasOrName() + "." + column.getName());
                }
            }
        }
        if (!plain.isEmpty()) {
            sql.append("\nGROUP BY ").append(String.join(", ", plain));
        }
    }

    private static void appendOrderBy(StringBuilder sql, QBQueryModel model) {
        if (model.getOrderItems().isEmpty()) {
            return;
        }
        List<String> items = new ArrayList<>();
        for (QBOrderItem item : model.getOrderItems()) {
            String ref = item.getColumn().getTable().getAliasOrName() + "." + item.getColumn().getName();
            items.add(ref + (item.isDescending() ? " DESC" : " ASC"));
        }
        sql.append("\nORDER BY ").append(String.join(", ", items));
    }

    private static void appendLimit(StringBuilder sql, QBQueryModel model, SQLDialect dialect) {
        if (model.getLimit() == null || model.getLimit() <= 0) {
            return;
        }
        try {
            String clause = dialect.getOffsetLimitQueryPart(0, model.getLimit());
            if (!CommonUtils.isEmpty(clause)) {
                sql.append("\n").append(clause.strip());
            }
        } catch (Exception e) {
            // Some dialects implement row limiting as a SELECT TOP n prefix rather than
            // a trailing clause and throw/ignore here - degrade gracefully rather than
            // breaking the whole preview.
            sql.append("\n-- NOTE: row limit not applied automatically for this dialect, add it manually");
        }
    }
}
