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
import org.jkiss.dbeaver.DBException;
import org.jkiss.dbeaver.Log;
import org.jkiss.dbeaver.model.runtime.DBRProgressMonitor;
import org.jkiss.dbeaver.model.struct.DBSEntityAssociation;
import org.jkiss.dbeaver.model.struct.DBSEntityAttribute;
import org.jkiss.dbeaver.model.struct.DBSEntityAttributeRef;
import org.jkiss.dbeaver.model.struct.rdb.DBSTableForeignKey;
import org.jkiss.utils.CommonUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks whether a pair of columns that the user just connected on the canvas
 * actually corresponds to a declared (or virtual) foreign key / primary key
 * relationship, so the UI can warn before silently building a join on two
 * unrelated columns (this is the "info message if there's no key on the
 * joined columns" behaviour requested for the feature).
 * <p>
 * This is a best-effort, metadata-only check: it never queries data, so it
 * cannot detect a join that is logically correct but not declared as a key in
 * the catalog (e.g. a convention-based relation without an actual FK
 * constraint) - those will simply be reported as "no key found", which is the
 * conservative, safe default.
 */
public final class QBKeyUtils {

    private static final Log log = Log.getLog(QBKeyUtils.class);

    private QBKeyUtils() {
    }

    /**
     * @return true if a foreign key declared on either side already links these
     * exact two columns (in either direction).
     */
    public static boolean isKeyBased(
        @NotNull DBRProgressMonitor monitor,
        @NotNull QBColumn source,
        @NotNull QBColumn target
    ) {
        return hasMatchingForeignKey(monitor, source, target) || hasMatchingForeignKey(monitor, target, source);
    }

    private static boolean hasMatchingForeignKey(
        @NotNull DBRProgressMonitor monitor,
        @NotNull QBColumn fkSide,
        @NotNull QBColumn pkSide
    ) {
        try {
            for (DBSEntityAssociation assoc : CommonUtils.safeCollection(
                fkSide.getTable().getEntity().getAssociations(monitor))
            ) {
                if (!(assoc instanceof DBSTableForeignKey fk)) {
                    continue;
                }
                for (DBSEntityAttributeRef ref : CommonUtils.safeList(fk.getAttributeReferences(monitor))) {
                    DBSEntityAttribute fkAttr = ref.getAttribute();
                    if (fkAttr == null || fkAttr != fkSide.getAttribute()) {
                        continue;
                    }
                    if (ref instanceof org.jkiss.dbeaver.model.struct.rdb.DBSTableForeignKeyColumn fkCol) {
                        DBSEntityAttribute refAttr = fkCol.getReferencedColumn();
                        if (refAttr == pkSide.getAttribute()) {
                            return true;
                        }
                    }
                }
            }
        } catch (DBException e) {
            log.debug("Can't resolve foreign keys for " + fkSide.getTable().getEntity().getName(), e);
        }
        return false;
    }

    /**
     * Builds the joins implied by foreign keys declared between a table that is
     * being added to the canvas and the tables already on it, in both
     * directions, so declared relationships are joined automatically while
     * everything else stays a manual drag. Only one join is created per table
     * pair (the first matching foreign key, on its first column), matching what
     * the canvas can show; the user can still change or delete it.
     */
    @NotNull
    public static List<QBJoin> findForeignKeyJoins(
        @NotNull DBRProgressMonitor monitor,
        @NotNull QBTable newTable,
        @NotNull List<QBTable> existingTables
    ) {
        List<QBJoin> result = new ArrayList<>();
        for (QBTable other : existingTables) {
            if (other == newTable || other.getEntity() == newTable.getEntity()) {
                continue;
            }
            QBJoin join = findForeignKeyJoin(monitor, newTable, other);
            if (join == null) {
                join = findForeignKeyJoin(monitor, other, newTable);
            }
            if (join != null) {
                result.add(join);
            }
        }
        return result;
    }

    private static QBJoin findForeignKeyJoin(
        @NotNull DBRProgressMonitor monitor,
        @NotNull QBTable fkTable,
        @NotNull QBTable pkTable
    ) {
        try {
            for (DBSEntityAssociation assoc : CommonUtils.safeCollection(fkTable.getEntity().getAssociations(monitor))) {
                if (!(assoc instanceof DBSTableForeignKey fk) || fk.getAssociatedEntity() != pkTable.getEntity()) {
                    continue;
                }
                for (DBSEntityAttributeRef ref : CommonUtils.safeList(fk.getAttributeReferences(monitor))) {
                    if (!(ref instanceof org.jkiss.dbeaver.model.struct.rdb.DBSTableForeignKeyColumn fkCol)) {
                        continue;
                    }
                    QBColumn fkColumn = fkCol.getAttribute() == null ? null : fkTable.getColumn(fkCol.getAttribute());
                    QBColumn pkColumn = fkCol.getReferencedColumn() == null ? null : pkTable.getColumn(fkCol.getReferencedColumn());
                    if (fkColumn != null && pkColumn != null) {
                        QBJoin join = new QBJoin(fkTable, pkTable, fkColumn, pkColumn);
                        join.setKeyBased(true);
                        return join;
                    }
                }
            }
        } catch (DBException e) {
            log.debug("Can't resolve foreign keys for " + fkTable.getEntity().getName(), e);
        }
        return null;
    }

    /**
     * Lighter, synchronous shortcut used when a progress monitor isn't readily
     * available (e.g. simple primary-key-to-primary-key heuristic): two columns
     * are considered "probably related" if both are primary key attributes of
     * their respective table and share the same (case-insensitive) name, which
     * covers the extremely common "id" / "&lt;table&gt;_id" convention even when
     * no FK constraint was declared in the catalog.
     */
    public static boolean looksLikeConventionalKey(@NotNull QBColumn source, @NotNull QBColumn target) {
        if (source.isPrimaryKey() || target.isPrimaryKey()) {
            String a = source.getName();
            String b = target.getName();
            return a.equalsIgnoreCase(b)
                || a.equalsIgnoreCase(target.getTable().getEntity().getName() + "_" + b)
                || b.equalsIgnoreCase(source.getTable().getEntity().getName() + "_" + a);
        }
        return false;
    }
}
