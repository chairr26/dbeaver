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
package org.jkiss.dbeaver.ui.editors.querybuilder.figures;

import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.GridData;
import org.eclipse.draw2d.GridLayout;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.PositionConstants;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.editors.erd.figures.CustomCheckBoxFigure;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;

import java.util.Locale;

/**
 * One column row inside a {@link QBTableFigure}:
 * [checkbox] name (left aligned) ...... TYPE PK/FK (o)
 * Ticking the checkbox adds the column to the SELECT list; dragging from the
 * row (the port dot on the right shows where) starts a JOIN.
 */
public class QBColumnFigure extends Figure {

    private final CustomCheckBoxFigure checkBox;
    private final Label nameLabel;
    private final Label typeLabel;
    private final QBPortFigure port;

    public QBColumnFigure(@NotNull QBColumn column) {
        GridLayout layout = new GridLayout(4, false);
        layout.marginHeight = 4;
        layout.marginWidth = 8;
        layout.horizontalSpacing = 8;
        setLayoutManager(layout);

        checkBox = new CustomCheckBoxFigure();
        checkBox.setSelected(column.isChecked());
        add(checkBox, new GridData(GridData.BEGINNING, GridData.CENTER, false, false));

        nameLabel = new Label(column.getName());
        nameLabel.setLabelAlignment(PositionConstants.LEFT);
        nameLabel.setForegroundColor(QBStyle.COLUMN_TEXT);
        add(nameLabel, new GridData(GridData.FILL, GridData.CENTER, true, false));

        typeLabel = new Label(buildTypeText(column));
        typeLabel.setLabelAlignment(PositionConstants.RIGHT);
        typeLabel.setForegroundColor(QBStyle.TYPE_TEXT);
        add(typeLabel, new GridData(GridData.END, GridData.CENTER, false, false));

        port = new QBPortFigure();
        add(port, new GridData(GridData.END, GridData.CENTER, false, false));
    }

    @NotNull
    private static String buildTypeText(@NotNull QBColumn column) {
        StringBuilder text = new StringBuilder();
        String typeName = column.getAttribute().getTypeName();
        if (typeName != null) {
            text.append(typeName.toUpperCase(Locale.ROOT));
        }
        if (column.isPrimaryKey()) {
            text.append(" PK");
        } else if (column.isForeignKey()) {
            text.append(" FK");
        }
        return text.toString();
    }

    @NotNull
    public CustomCheckBoxFigure getCheckBox() {
        return checkBox;
    }

    @NotNull
    public Label getNameLabel() {
        return nameLabel;
    }

    @NotNull
    public QBPortFigure getPort() {
        return port;
    }
}
