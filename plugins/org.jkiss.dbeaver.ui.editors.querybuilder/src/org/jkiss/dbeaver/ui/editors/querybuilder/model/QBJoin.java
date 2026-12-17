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

/**
 * A JOIN edge between two tables on the canvas, created by dragging a
 * connection from one column to another (see
 * org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBColumnConnectionEditPolicy).
 * <p>
 * Unlike org.jkiss.dbeaver.ui.editors.erd.command.AssociationCreateCommand,
 * creating a QBJoin never touches the data source's virtual foreign key model -
 * it is purely a SQL-generation concern local to this query.
 */
public class QBJoin extends QBModelObject {

    private final QBTable sourceTable;
    private final QBTable targetTable;
    private QBColumn sourceColumn;
    private QBColumn targetColumn;
    private QBJoinType joinType = QBJoinType.INNER;

    /**
     * True when the pair of columns was verified against a real/virtual foreign
     * key or a matching primary key at creation time. Used purely to drive the
     * "no key found, are you sure?" warning shown to the user - it never blocks
     * query generation.
     */
    private boolean keyBased;

    public QBJoin(@NotNull QBTable sourceTable, @NotNull QBTable targetTable,
                  @NotNull QBColumn sourceColumn, @NotNull QBColumn targetColumn) {
        this.sourceTable = sourceTable;
        this.targetTable = targetTable;
        this.sourceColumn = sourceColumn;
        this.targetColumn = targetColumn;
    }

    @NotNull
    public QBTable getSourceTable() {
        return sourceTable;
    }

    @NotNull
    public QBTable getTargetTable() {
        return targetTable;
    }

    @NotNull
    public QBColumn getSourceColumn() {
        return sourceColumn;
    }

    @NotNull
    public QBColumn getTargetColumn() {
        return targetColumn;
    }

    @NotNull
    public QBJoinType getJoinType() {
        return joinType;
    }

    public void setJoinType(@NotNull QBJoinType joinType) {
        if (this.joinType != joinType) {
            QBJoinType old = this.joinType;
            this.joinType = joinType;
            firePropertyChange(PROP_JOIN_TYPE, old, joinType);
        }
    }

    public boolean isKeyBased() {
        return keyBased;
    }

    public void setKeyBased(boolean keyBased) {
        this.keyBased = keyBased;
    }

    /**
     * The "ON a.col = b.col" fragment, without the leading "ON " keyword.
     * Does not apply to CROSS joins (see {@link QBJoinType#supportsCondition()}).
     */
    public String getConditionText() {
        return sourceTable.getAliasOrName() + "." + sourceColumn.getName()
            + " = "
            + targetTable.getAliasOrName() + "." + targetColumn.getName();
    }

    @Override
    public String toString() {
        return joinType.getShortLabel() + ": " + getConditionText();
    }
}
