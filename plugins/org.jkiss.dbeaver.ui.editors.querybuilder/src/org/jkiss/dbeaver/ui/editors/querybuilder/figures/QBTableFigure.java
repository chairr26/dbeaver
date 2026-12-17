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

import org.eclipse.draw2d.BorderLayout;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.PositionConstants;
import org.eclipse.draw2d.ToolbarLayout;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.jkiss.code.NotNull;
import org.jkiss.code.Nullable;

/**
 * A table on the canvas, drawn as a rounded card: colored header with the
 * table name and a close button, then one {@link QBColumnFigure} per column.
 */
public class QBTableFigure extends Figure {

    private static final int SHADOW = 3;

    private final Figure header;
    private final Label titleLabel;
    private final QBAliasPillFigure aliasPill;
    private final QBCloseButtonFigure closeButton;
    private final Figure columnsPane;

    public QBTableFigure(@NotNull String title) {
        ToolbarLayout layout = new ToolbarLayout(false);
        layout.setStretchMinorAxis(true);
        layout.setSpacing(0);
        setLayoutManager(layout);
        setBorder(new MarginBorder(0, 0, SHADOW + 4, 1));

        header = new Figure();
        header.setLayoutManager(new BorderLayout());
        header.setBorder(new MarginBorder(8, 14, 8, 10));
        titleLabel = new Label(title);
        titleLabel.setForegroundColor(QBStyle.HEADER_TEXT);
        titleLabel.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DEFAULT_FONT));
        titleLabel.setLabelAlignment(PositionConstants.LEFT);

        Figure titleRow = new Figure();
        ToolbarLayout titleLayout = new ToolbarLayout(true);
        titleLayout.setSpacing(8);
        titleLayout.setMinorAlignment(ToolbarLayout.ALIGN_CENTER);
        titleRow.setLayoutManager(titleLayout);
        titleRow.add(titleLabel);
        aliasPill = new QBAliasPillFigure();
        titleRow.add(aliasPill);
        header.add(titleRow, BorderLayout.CENTER);
        closeButton = new QBCloseButtonFigure(QBStyle.HEADER_CLOSE_BG, QBStyle.HEADER_TEXT);
        header.add(closeButton, BorderLayout.RIGHT);
        add(header);

        columnsPane = new Figure();
        ToolbarLayout columnsLayout = new ToolbarLayout(false);
        columnsLayout.setStretchMinorAxis(true);
        columnsLayout.setSpacing(0);
        columnsPane.setLayoutManager(columnsLayout);
        columnsPane.setBorder(new MarginBorder(4, 2, 2, 2));
        add(columnsPane);
    }

    @Override
    public Dimension getPreferredSize(int wHint, int hHint) {
        Dimension size = super.getPreferredSize(wHint, hHint).getCopy();
        size.width = Math.max(size.width, QBStyle.CARD_MIN_WIDTH);
        return size;
    }

    @Override
    protected void paintFigure(Graphics g) {
        Rectangle r = getBounds();
        Rectangle card = new Rectangle(r.x, r.y, r.width - 2, r.height - SHADOW - 1);
        int arc = QBStyle.CARD_ARC;
        g.setAntialias(SWT.ON);

        g.setBackgroundColor(QBStyle.CARD_SHADOW);
        g.fillRoundRectangle(card.getTranslated(1, SHADOW), arc, arc);

        g.setBackgroundColor(QBStyle.CARD_BG);
        g.fillRoundRectangle(card, arc, arc);

        // header: rounded on top, square where it meets the column list
        int headerHeight = header.getBounds().height;
        g.pushState();
        g.clipRect(new Rectangle(card.x, card.y, card.width + 1, headerHeight));
        g.setBackgroundColor(QBStyle.HEADER_BG);
        g.fillRoundRectangle(new Rectangle(card.x, card.y, card.width, headerHeight + arc), arc, arc);
        g.popState();

        g.setForegroundColor(QBStyle.CARD_BORDER);
        g.setLineWidth(1);
        g.drawRoundRectangle(card, arc, arc);
    }

    /**
     * @param alias the alias to show next to the name, or null when the table
     *              is used under its own name
     */
    public void setTitle(@NotNull String title, @Nullable String alias) {
        titleLabel.setText(title);
        aliasPill.setAlias(alias);
    }

    @NotNull
    public IFigure getAliasButton() {
        return aliasPill;
    }

    @NotNull
    public IFigure getCloseButton() {
        return closeButton;
    }

    @NotNull
    public IFigure getColumnsPane() {
        return columnsPane;
    }
}
