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

import org.eclipse.draw2d.FigureUtilities;
import org.eclipse.draw2d.FreeformLayer;
import org.eclipse.draw2d.FreeformLayout;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Viewport;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.swt.SWT;

/**
 * The canvas background: a soft dotted grid, plus a hint in the middle of
 * the visible area while the canvas is still empty.
 */
public class QBCanvasFigure extends FreeformLayer {

    private static final int GRID = 20;
    private static final String EMPTY_HINT = "Drag tables here from the Database Navigator";

    private boolean empty = true;

    public QBCanvasFigure() {
        setLayoutManager(new FreeformLayout());
        setOpaque(true);
        setBackgroundColor(QBStyle.CANVAS_BG);
    }

    public void setEmpty(boolean empty) {
        if (this.empty != empty) {
            this.empty = empty;
            repaint();
        }
    }

    @Override
    protected void paintFigure(Graphics g) {
        Rectangle clip = g.getClip(new Rectangle());
        g.setBackgroundColor(QBStyle.CANVAS_BG);
        g.fillRectangle(clip);

        // only the dots inside the repaint area are drawn
        g.setBackgroundColor(QBStyle.CANVAS_DOT);
        int startX = Math.floorDiv(clip.x, GRID) * GRID;
        int startY = Math.floorDiv(clip.y, GRID) * GRID;
        for (int x = startX; x <= clip.right(); x += GRID) {
            for (int y = startY; y <= clip.bottom(); y += GRID) {
                g.fillRectangle(x, y, 2, 2);
            }
        }

        if (empty) {
            Rectangle visible = getVisibleArea();
            g.setAntialias(SWT.ON);
            g.setForegroundColor(QBStyle.CANVAS_HINT);
            Dimension size = FigureUtilities.getTextExtents(EMPTY_HINT, g.getFont());
            g.drawString(EMPTY_HINT,
                visible.x + (visible.width - size.width) / 2,
                visible.y + (visible.height - size.height) / 2);
        }
    }

    private Rectangle getVisibleArea() {
        for (IFigure f = getParent(); f != null; f = f.getParent()) {
            if (f instanceof Viewport viewport) {
                return new Rectangle(viewport.getViewLocation(), viewport.getClientArea().getSize());
            }
        }
        return getBounds().getCopy();
    }
}
