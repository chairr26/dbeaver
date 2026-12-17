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

import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.GridData;
import org.eclipse.draw2d.GridLayout;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.jface.resource.JFaceResources;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.editors.erd.figures.CustomCheckBoxFigure;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;

/**
 * One row inside a {@link QBTableFigure}: a checkbox (ticked = included in the
 * generated SELECT list) + the column name + its data type, with the primary
 * key attribute shown in bold - exactly the gesture already offered by
 * org.jkiss.dbeaver.ui.editors.erd.figures.AttributeItemFigure, just repurposed
 * here for query building instead of diagram visibility. Dragging a connector
 * out of this row's right-hand anchor starts a JOIN
 * (see org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBColumnConnectionEditPolicy).
 */
public class QBColumnFigure extends Figure {

    private final CustomCheckBoxFigure checkBox;
    private final Label nameLabel;
    private final Label typeLabel;

    public QBColumnFigure(@NotNull QBColumn column) {
        GridLayout layout = new GridLayout(3, false);
        layout.marginHeight = 2;
        layout.marginWidth = 4;
        layout.horizontalSpacing = 4;
        setLayoutManager(layout);
        setBorder(new MarginBorder(1, 0, 1, 0));

        checkBox = new CustomCheckBoxFigure();
        checkBox.setSelected(column.isChecked());
        add(checkBox);

        nameLabel = new Label(column.getName());
        if (column.isPrimaryKey()) {
            // A draw2d Label has no font of its own until it is added to a
            // canvas, so take the shared bold font from the JFace registry
            // (owned and disposed by JFace, never by this figure).
            nameLabel.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DEFAULT_FONT));
        }
        add(nameLabel, new GridData(GridData.FILL, GridData.CENTER, true, false));

        typeLabel = new Label(column.getAttribute().getTypeName());
        typeLabel.setForegroundColor(ColorConstants.gray);
        add(typeLabel);
    }

    @NotNull
    public CustomCheckBoxFigure getCheckBox() {
        return checkBox;
    }

    @NotNull
    public Label getNameLabel() {
        return nameLabel;
    }
}
