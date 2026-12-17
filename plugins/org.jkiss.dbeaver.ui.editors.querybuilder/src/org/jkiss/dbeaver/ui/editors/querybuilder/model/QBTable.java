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

import org.eclipse.draw2d.geometry.Point;
import org.jkiss.code.NotNull;
import org.jkiss.code.Nullable;
import org.jkiss.dbeaver.DBException;
import org.jkiss.dbeaver.Log;
import org.jkiss.dbeaver.model.DBUtils;
import org.jkiss.dbeaver.model.runtime.DBRProgressMonitor;
import org.jkiss.dbeaver.model.struct.DBSEntity;
import org.jkiss.dbeaver.model.struct.DBSEntityAssociation;
import org.jkiss.dbeaver.model.struct.DBSEntityAttribute;
import org.jkiss.dbeaver.model.struct.DBSEntityConstraint;
import org.jkiss.dbeaver.model.struct.DBSEntityConstraintType;
import org.jkiss.dbeaver.model.struct.DBSEntityReferrer;
import org.jkiss.dbeaver.model.struct.rdb.DBSTableForeignKey;
import org.jkiss.utils.CommonUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A table (or view) instance placed on the Query Builder canvas.
 * A single underlying {@link DBSEntity} can be added more than once - each
 * placement is its own QBTable with its own alias, exactly like a real
 * "FROM foo f1, foo f2" self-join.
 */
public class QBTable extends QBModelObject {

    private static final Log log = Log.getLog(QBTable.class);

    private final DBSEntity entity;
    private String alias;
    private Point location = new Point(0, 0);
    private final List<QBColumn> columns = new ArrayList<>();
    private Set<DBSEntityAttribute> primaryKeyAttributes;
    private Set<DBSEntityAttribute> foreignKeyAttributes;

    public QBTable(@NotNull DBSEntity entity, @NotNull String alias) {
        this.entity = entity;
        this.alias = alias;
    }

    @NotNull
    public DBSEntity getEntity() {
        return entity;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(@NotNull String alias) {
        if (!alias.equals(this.alias)) {
            String old = this.alias;
            this.alias = alias;
            firePropertyChange(PROP_CHILD, old, alias);
        }
    }

    @NotNull
    public String getAliasOrName() {
        return CommonUtils.isEmpty(alias) ? entity.getName() : alias;
    }

    @NotNull
    public Point getLocation() {
        return location;
    }

    public void setLocation(@NotNull Point location) {
        this.location = location;
        firePropertyChange(PROP_LOCATION, null, location);
    }

    @NotNull
    public List<QBColumn> getColumns() {
        return columns;
    }

    public void addColumn(@NotNull QBColumn column) {
        columns.add(column);
        firePropertyChange(PROP_CHILD, null, column);
    }

    @Nullable
    public QBColumn getColumn(@NotNull DBSEntityAttribute attribute) {
        for (QBColumn column : columns) {
            if (column.getAttribute() == attribute || column.getAttribute().equals(attribute)) {
                return column;
            }
        }
        return null;
    }

    public List<QBColumn> getCheckedColumns() {
        return columns.stream().filter(QBColumn::isChecked).toList();
    }

    /**
     * Loads the attribute list from the live data source metadata and wraps each
     * one in a QBColumn. Must be called off the UI thread.
     */
    public void loadColumns(@NotNull DBRProgressMonitor monitor) throws DBException {
        columns.clear();
        List<? extends DBSEntityAttribute> attributes = entity.getAttributes(monitor);
        if (attributes != null) {
            for (DBSEntityAttribute attribute : attributes) {
                // skip system/pseudo columns (e.g. PostgreSQL ctid, xmin), as the ER Diagram does
                if (DBUtils.isHiddenObject(attribute)) {
                    continue;
                }
                columns.add(new QBColumn(this, attribute));
            }
        }
        resolvePrimaryKey(monitor);
        resolveForeignKeys(monitor);
    }

    private void resolveForeignKeys(@NotNull DBRProgressMonitor monitor) {
        foreignKeyAttributes = new HashSet<>();
        try {
            for (DBSEntityAssociation association : CommonUtils.safeCollection(entity.getAssociations(monitor))) {
                if (association instanceof DBSTableForeignKey fk) {
                    for (var ref : CommonUtils.safeList(fk.getAttributeReferences(monitor))) {
                        if (ref.getAttribute() != null) {
                            foreignKeyAttributes.add(ref.getAttribute());
                        }
                    }
                }
            }
        } catch (DBException e) {
            log.debug("Can't resolve foreign keys for " + entity.getName(), e);
        }
    }

    public boolean isForeignKeyAttribute(@NotNull DBSEntityAttribute attribute) {
        return foreignKeyAttributes != null && foreignKeyAttributes.contains(attribute);
    }

    private void resolvePrimaryKey(@NotNull DBRProgressMonitor monitor) {
        primaryKeyAttributes = new HashSet<>();
        try {
            for (var constraint : CommonUtils.safeCollection(entity.getConstraints(monitor))) {
                if (constraint.getConstraintType() == DBSEntityConstraintType.PRIMARY_KEY
                    && constraint instanceof DBSEntityReferrer referrer) {
                    for (var ref : CommonUtils.safeList(referrer.getAttributeReferences(monitor))) {
                        if (ref.getAttribute() != null) {
                            primaryKeyAttributes.add(ref.getAttribute());
                        }
                    }
                }
            }
        } catch (DBException e) {
            log.debug("Can't resolve primary key for " + entity.getName(), e);
        }
    }

    public boolean isPrimaryKeyAttribute(@NotNull DBSEntityAttribute attribute) {
        return primaryKeyAttributes != null && primaryKeyAttributes.contains(attribute);
    }

    @Override
    public String toString() {
        return getAliasOrName();
    }
}
