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
package org.jkiss.dbeaver.ui.editors.querybuilder.model;

import org.jkiss.code.NotNull;
import org.jkiss.code.Nullable;
import org.jkiss.dbeaver.model.DBPDataSource;
import org.jkiss.dbeaver.model.struct.DBSEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Root model of a single Visual Query Builder document: the set of tables
 * placed on the canvas, the joins between them, the WHERE conditions and the
 * ORDER BY list. {@link org.jkiss.dbeaver.ui.editors.querybuilder.sql.QBSQLGenerator}
 * turns this into the actual SQL text shown in the preview panel.
 */
public class QBQueryModel extends QBModelObject {

    private final DBPDataSource dataSource;
    private final List<QBTable> tables = new ArrayList<>();
    private final List<QBJoin> joins = new ArrayList<>();
    private final List<QBCondition> conditions = new ArrayList<>();
    private final List<QBOrderItem> orderItems = new ArrayList<>();
    /** SELECT list order: columns in the order they were ticked, or as rearranged by the user. */
    private final List<QBColumn> selectOrder = new ArrayList<>();
    private boolean distinct;
    private Integer limit;

    public QBQueryModel(@NotNull DBPDataSource dataSource) {
        this.dataSource = dataSource;
    }

    @NotNull
    public DBPDataSource getDataSource() {
        return dataSource;
    }

    @NotNull
    public List<QBTable> getTables() {
        return tables;
    }

    public void addTable(@NotNull QBTable table) {
        tables.add(table);
        firePropertyChange(PROP_CHILD, null, table);
    }

    public void removeTable(@NotNull QBTable table) {
        tables.remove(table);
        // a table cannot be removed without also removing every join that touches it,
        // otherwise the generator would emit a dangling ON clause
        joins.removeIf(j -> j.getSourceTable() == table || j.getTargetTable() == table);
        conditions.removeIf(c -> c.getColumn().getTable() == table);
        orderItems.removeIf(o -> o.getColumn().getTable() == table);
        firePropertyChange(PROP_CHILD, table, null);
    }

    /**
     * Generates a short, unique alias for a new placement of the given entity,
     * e.g. "orders", "orders2", "orders3"... so that self-joins are possible.
     */
    @NotNull
    public String generateAlias(@NotNull DBSEntity entity) {
        Set<String> used = new HashSet<>();
        for (QBTable t : tables) {
            used.add(t.getAliasOrName().toLowerCase());
        }
        String base = entity.getName().toLowerCase();
        if (!used.contains(base)) {
            return entity.getName();
        }
        int i = 2;
        while (used.contains(base + i)) {
            i++;
        }
        return entity.getName() + i;
    }

    @NotNull
    public List<QBJoin> getJoins() {
        return joins;
    }

    public void addJoin(@NotNull QBJoin join) {
        joins.add(join);
        firePropertyChange(PROP_CHILD, null, join);
    }

    public void removeJoin(@NotNull QBJoin join) {
        joins.remove(join);
        firePropertyChange(PROP_CHILD, join, null);
    }

    /**
     * Existing join, if any, directly connecting these two tables (in either direction).
     */
    @Nullable
    public QBJoin findJoinBetween(@NotNull QBTable a, @NotNull QBTable b) {
        for (QBJoin j : joins) {
            if ((j.getSourceTable() == a && j.getTargetTable() == b)
                || (j.getSourceTable() == b && j.getTargetTable() == a)) {
                return j;
            }
        }
        return null;
    }

    @NotNull
    public List<QBCondition> getConditions() {
        return conditions;
    }

    public void addCondition(@NotNull QBCondition condition) {
        conditions.add(condition);
        firePropertyChange(PROP_CONDITION, null, condition);
    }

    public void removeCondition(@NotNull QBCondition condition) {
        conditions.remove(condition);
        firePropertyChange(PROP_CONDITION, condition, null);
    }

    @NotNull
    public List<QBOrderItem> getOrderItems() {
        return orderItems;
    }

    public void addOrderItem(@NotNull QBOrderItem item) {
        orderItems.add(item);
        firePropertyChange(PROP_ORDER, null, item);
    }

    public void removeOrderItem(@NotNull QBOrderItem item) {
        orderItems.remove(item);
        firePropertyChange(PROP_ORDER, item, null);
    }

    public boolean isDistinct() {
        return distinct;
    }

    public void setDistinct(boolean distinct) {
        this.distinct = distinct;
    }

    @Nullable
    public Integer getLimit() {
        return limit;
    }

    public void setLimit(@Nullable Integer limit) {
        this.limit = limit;
    }

    /**
     * Tables that are not reachable from the first table through the current join
     * graph. A non-empty result means the generated FROM clause would contain more
     * than one independent group, i.e. an accidental cartesian product - the UI
     * surfaces this as a warning rather than silently generating a huge result set.
     */
    @NotNull
    public List<QBTable> findUnjoinedTables() {
        List<QBTable> result = new ArrayList<>(tables);
        if (result.isEmpty()) {
            return result;
        }
        Set<QBTable> reachable = new HashSet<>();
        List<QBTable> frontier = new ArrayList<>();
        frontier.add(result.getFirst());
        reachable.add(result.getFirst());
        while (!frontier.isEmpty()) {
            QBTable current = frontier.removeLast();
            for (QBJoin j : joins) {
                QBTable other = null;
                if (j.getSourceTable() == current) {
                    other = j.getTargetTable();
                } else if (j.getTargetTable() == current) {
                    other = j.getSourceTable();
                }
                if (other != null && reachable.add(other)) {
                    frontier.add(other);
                }
            }
        }
        result.removeAll(reachable);
        return result;
    }

    /**
     * Checked columns of all tables, in SELECT order. Newly ticked columns go
     * to the end; unticked columns and columns of removed tables drop out.
     */
    @NotNull
    public List<QBColumn> getSelectedColumns() {
        selectOrder.removeIf(c -> !c.isChecked() || !tables.contains(c.getTable()));
        for (QBTable table : tables) {
            for (QBColumn column : table.getCheckedColumns()) {
                if (!selectOrder.contains(column)) {
                    selectOrder.add(column);
                }
            }
        }
        return new ArrayList<>(selectOrder);
    }

    public void setSelectOrder(@NotNull List<QBColumn> order) {
        selectOrder.clear();
        selectOrder.addAll(order);
    }
}
