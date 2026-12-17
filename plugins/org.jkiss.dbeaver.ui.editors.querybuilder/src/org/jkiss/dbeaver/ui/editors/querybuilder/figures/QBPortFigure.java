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
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.swt.SWT;

/**
 * The round connection port at the right end of every column row - shows the
 * user where to start dragging a JOIN, and fills in once the column is joined.
 */
public class QBPortFigure extends Figure {

    private boolean connected;

    /** Port size; the ring and the inner dot are both centred on SIZE / 2. */
    public static final int SIZE = 13;
    public static final int CENTER = SIZE / 2;

    public QBPortFigure() {
        setPreferredSize(new Dimension(SIZE, SIZE));
    }

    public void setConnected(boolean connected) {
        if (this.connected != connected) {
            this.connected = connected;
            repaint();
        }
    }

    @Override
    protected void paintFigure(Graphics g) {
        Rectangle r = getBounds();
        int cx = r.x + CENTER;
        int cy = r.y + r.height / 2;
        // drawOval(w) covers w + 1 pixels and fillOval(w) covers w pixels, so
        // these two are pixel-exact concentric circles around (cx, cy)
        Rectangle circle = new Rectangle(cx - 5, cy - 5, 10, 10);
        g.setAntialias(SWT.ON);
        g.setBackgroundColor(QBStyle.CARD_BG);
        g.fillOval(circle);
        g.setForegroundColor(QBStyle.LINK);
        g.setLineWidth(2);
        g.drawOval(circle);
        if (connected) {
            g.setBackgroundColor(QBStyle.LINK);
            g.fillOval(new Rectangle(cx - 2, cy - 2, 5, 5));
        }
    }
}
