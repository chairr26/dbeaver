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

import org.eclipse.draw2d.AbstractConnectionAnchor;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.geometry.Rectangle;
import org.jkiss.code.NotNull;

/**
 * Attaches a join line to a column row: on the row's port dot when the other
 * end lies to the right (or roughly above/below), on the row's left edge when
 * the other end is clearly to the left - so lines never cut through a card.
 */
public class QBPortAnchor extends AbstractConnectionAnchor {

    private final QBColumnFigure row;

    public QBPortAnchor(@NotNull QBColumnFigure row) {
        super(row);
        this.row = row;
    }

    public boolean isRightSide(@NotNull Point reference) {
        Rectangle r = getAbsoluteBounds();
        return reference.x >= r.x;
    }

    @Override
    public Point getLocation(Point reference) {
        // the line ends exactly in the middle of the port dot
        Rectangle portBounds = row.getPort().getBounds();
        Point portCenter = new Point(portBounds.x + QBPortFigure.CENTER, portBounds.y + portBounds.height / 2);
        row.getPort().translateToAbsolute(portCenter);
        Rectangle r = getAbsoluteBounds();
        if (reference.x >= r.x) {
            return portCenter;
        }
        return new Point(r.x, portCenter.y);
    }

    private Rectangle getAbsoluteBounds() {
        Rectangle r = getOwner().getBounds().getCopy();
        getOwner().translateToAbsolute(r);
        return r;
    }
}
