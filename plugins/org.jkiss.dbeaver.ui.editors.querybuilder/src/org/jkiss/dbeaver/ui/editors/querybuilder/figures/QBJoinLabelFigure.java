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

import org.eclipse.draw2d.Cursors;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.ToolbarLayout;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoinType;

/**
 * The pill-shaped badge in the middle of a join line: "INNER (x)".
 * Clicking the text opens the join type menu, clicking (x) removes the join
 * (wired in org.jkiss.dbeaver.ui.editors.querybuilder.part.QBJoinPart).
 * Joins without a backing foreign key are shown in amber as a hint.
 */
public class QBJoinLabelFigure extends Figure {

    private final Label typeLabel;
    private final QBCloseButtonFigure closeButton;
    private Color fill = QBStyle.BADGE_BG;
    private Color outline = QBStyle.BADGE_BORDER;

    public QBJoinLabelFigure() {
        ToolbarLayout layout = new ToolbarLayout(true);
        layout.setSpacing(6);
        layout.setMinorAlignment(ToolbarLayout.ALIGN_CENTER);
        setLayoutManager(layout);
        setBorder(new MarginBorder(3, 10, 3, 4));

        typeLabel = new Label("INNER");
        typeLabel.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DEFAULT_FONT));
        typeLabel.setForegroundColor(QBStyle.BADGE_TEXT);
        typeLabel.setCursor(Cursors.HAND);
        add(typeLabel);

        closeButton = new QBCloseButtonFigure(QBStyle.CLOSE_BG, QBStyle.CLOSE_FG);
        add(closeButton);
    }

    @Override
    protected void paintFigure(Graphics g) {
        Rectangle r = getBounds().getCopy();
        r.width -= 1;
        r.height -= 1;
        g.setAntialias(SWT.ON);
        g.setBackgroundColor(fill);
        g.fillRoundRectangle(r, r.height, r.height);
        g.setForegroundColor(outline);
        g.setLineWidth(1);
        g.drawRoundRectangle(r, r.height, r.height);
    }

    public void setJoinType(@NotNull QBJoinType type) {
        typeLabel.setText(type.getShortLabel());
    }

    public void setKeyBased(boolean keyBased) {
        fill = keyBased ? QBStyle.BADGE_BG : QBStyle.BADGE_NO_KEY_BG;
        outline = keyBased ? QBStyle.BADGE_BORDER : QBStyle.BADGE_NO_KEY_BORDER;
        typeLabel.setForegroundColor(keyBased ? QBStyle.BADGE_TEXT : QBStyle.BADGE_NO_KEY_TEXT);
        setToolTip(new Label(keyBased
            ? "This join follows a declared foreign key. Click to change the join type."
            : "No foreign key found between these columns - double check this join condition. Click to change the join type."));
        repaint();
    }

    @NotNull
    public Label getTypeLabel() {
        return typeLabel;
    }

    @NotNull
    public IFigure getCloseButton() {
        return closeButton;
    }
}
