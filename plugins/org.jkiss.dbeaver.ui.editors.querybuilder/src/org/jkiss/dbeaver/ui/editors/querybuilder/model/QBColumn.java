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
import org.jkiss.dbeaver.model.struct.DBSEntityAttribute;

/**
 * A single column of a {@link QBTable} as it participates in the visual query.
 * Mirrors the "checkbox per attribute" gesture already used by the ERD editor
 * (see org.jkiss.dbeaver.ui.editors.erd.figures.AttributeItemFigure /
 * CustomCheckBoxFigure), but here "checked" means "included in the SELECT list"
 * rather than "visible on the diagram".
 */
public class QBColumn extends QBModelObject {

    private final QBTable table;
    private final DBSEntityAttribute attribute;
    private boolean checked;
    private String outputAlias;
    private QBAggregateFunction aggregateFunction = QBAggregateFunction.NONE;

    public QBColumn(@NotNull QBTable table, @NotNull DBSEntityAttribute attribute) {
        this.table = table;
        this.attribute = attribute;
    }

    @NotNull
    public QBTable getTable() {
        return table;
    }

    @NotNull
    public DBSEntityAttribute getAttribute() {
        return attribute;
    }

    public String getName() {
        return attribute.getName();
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        if (this.checked != checked) {
            this.checked = checked;
            firePropertyChange(PROP_CHECKED, !checked, checked);
        }
    }

    public String getOutputAlias() {
        return outputAlias;
    }

    public void setOutputAlias(String outputAlias) {
        this.outputAlias = outputAlias;
    }

    @NotNull
    public QBAggregateFunction getAggregateFunction() {
        return aggregateFunction;
    }

    public void setAggregateFunction(@NotNull QBAggregateFunction aggregateFunction) {
        this.aggregateFunction = aggregateFunction;
    }

    public boolean isPrimaryKey() {
        return table.isPrimaryKeyAttribute(attribute);
    }

    public boolean isForeignKey() {
        return table.isForeignKeyAttribute(attribute);
    }

    @Override
    public String toString() {
        return table.getAliasOrName() + "." + getName();
    }
}
