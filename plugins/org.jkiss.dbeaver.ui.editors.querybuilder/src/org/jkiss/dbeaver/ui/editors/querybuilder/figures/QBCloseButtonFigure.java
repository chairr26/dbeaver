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
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.jkiss.code.NotNull;

/**
 * A small round "x" button, used on join badges and on table card headers.
 */
public class QBCloseButtonFigure extends Figure {

    private final Color background;
    private final Color foreground;

    public QBCloseButtonFigure(@NotNull Color background, @NotNull Color foreground) {
        this.background = background;
        this.foreground = foreground;
        setPreferredSize(new Dimension(16, 16));
        setCursor(Cursors.HAND);
    }

    @Override
    protected void paintFigure(Graphics g) {
        Rectangle r = getBounds().getCopy();
        int size = Math.min(r.width, r.height) - 1;
        Rectangle circle = new Rectangle(r.x + (r.width - size) / 2, r.y + (r.height - size) / 2, size, size);
        g.setAntialias(SWT.ON);
        g.setBackgroundColor(background);
        g.fillOval(circle);
        g.setForegroundColor(foreground);
        g.setLineWidth(2);
        int pad = size / 3;
        g.drawLine(circle.x + pad, circle.y + pad, circle.right() - pad, circle.bottom() - pad);
        g.drawLine(circle.right() - pad, circle.y + pad, circle.x + pad, circle.bottom() - pad);
    }
}
