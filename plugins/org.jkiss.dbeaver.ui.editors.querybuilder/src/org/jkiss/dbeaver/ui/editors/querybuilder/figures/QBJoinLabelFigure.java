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
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.LineBorder;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.ToolbarLayout;
import org.eclipse.swt.graphics.Color;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoinType;

/**
 * The small floating badge drawn at the midpoint of a join connection, e.g.
 * "INNER [x]" - matches the pill shown on the connection line in the feature's
 * reference screenshot. Clicking the type text opens a dropdown to change the
 * join type (see org.jkiss.dbeaver.ui.editors.querybuilder.part.QBJoinPart),
 * clicking the "x" removes the join.
 */
public class QBJoinLabelFigure extends Figure {

    private static final Color KEY_BASED_BG = new Color(null, 235, 240, 255);
    private static final Color NO_KEY_BG = new Color(null, 255, 240, 220);

    private final Label typeLabel;
    private final Label closeButton;

    public QBJoinLabelFigure() {
        ToolbarLayout layout = new ToolbarLayout(true);
        layout.setSpacing(4);
        setLayoutManager(layout);
        setBorder(new LineBorder(ColorConstants.gray, 1));
        setOpaque(true);
        setBorder(new org.eclipse.draw2d.CompoundBorder(new LineBorder(ColorConstants.gray, 1), new MarginBorder(2, 6, 2, 4)));

        typeLabel = new Label("INNER");
        add(typeLabel);

        closeButton = new Label("\u2715");
        closeButton.setForegroundColor(ColorConstants.red);
        add(closeButton);
    }

    public void setJoinType(@NotNull QBJoinType type) {
        typeLabel.setText(type.getShortLabel());
    }

    public void setKeyBased(boolean keyBased) {
        setBackgroundColor(keyBased ? KEY_BASED_BG : NO_KEY_BG);
        setToolTip(new Label(keyBased
            ? "This join follows a declared foreign key"
            : "No foreign key found between these columns - double check this join condition"));
    }

    @NotNull
    public Label getTypeLabel() {
        return typeLabel;
    }

    @NotNull
    public Label getCloseButton() {
        return closeButton;
    }
}
