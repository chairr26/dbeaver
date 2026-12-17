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

import org.eclipse.draw2d.*;
import org.eclipse.swt.graphics.Color;
import org.jkiss.code.NotNull;

/**
 * The box drawn on the canvas for a single {@link org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable}:
 * a colored title bar (table/alias name) over a stack of column rows, each
 * built by {@link QBColumnFigure}. Visually modeled after the "employees" /
 * "attendance" boxes from the feature's reference screenshot and structurally
 * close to org.jkiss.dbeaver.ui.editors.erd.figures.EntityFigure.
 */
public class QBTableFigure extends Figure {

    private final Label titleLabel;
    private final Figure columnsPane;

    public QBTableFigure(@NotNull String title) {
        ToolbarLayout layout = new ToolbarLayout(false);
        layout.setSpacing(0);
        setLayoutManager(layout);
        setBorder(new LineBorder(ColorConstants.gray, 1));
        setOpaque(true);

        titleLabel = new Label(title);
        titleLabel.setForegroundColor(ColorConstants.white);
        titleLabel.setBackgroundColor(new Color(null, 94, 98, 214));
        titleLabel.setOpaque(true);
        titleLabel.setBorder(new MarginBorder(4, 8, 4, 8));
        titleLabel.setLabelAlignment(PositionConstants.LEFT);
        add(titleLabel);

        columnsPane = new Figure();
        ToolbarLayout columnsLayout = new ToolbarLayout(false);
        columnsLayout.setSpacing(0);
        columnsPane.setLayoutManager(columnsLayout);
        columnsPane.setBackgroundColor(ColorConstants.white);
        columnsPane.setOpaque(true);
        columnsPane.setBorder(new MarginBorder(2));
        add(columnsPane);
    }

    public void setTitle(@NotNull String title) {
        titleLabel.setText(title);
    }

    @NotNull
    public IFigure getColumnsPane() {
        return columnsPane;
    }

    public void setHighlighted(boolean highlighted) {
        setBorder(new LineBorder(highlighted ? ColorConstants.blue : ColorConstants.gray, highlighted ? 2 : 1));
    }
}
