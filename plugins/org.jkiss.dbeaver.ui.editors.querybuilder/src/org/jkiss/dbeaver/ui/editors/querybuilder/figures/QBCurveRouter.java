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

import org.eclipse.draw2d.AbstractRouter;
import org.eclipse.draw2d.Connection;
import org.eclipse.draw2d.ConnectionAnchor;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.geometry.PointList;

/**
 * Routes join lines as smooth horizontal S-curves (a cubic Bezier sampled
 * into short segments), so standard draw2d hit-testing, bounds and the
 * midpoint badge locator keep working unchanged.
 */
public class QBCurveRouter extends AbstractRouter {

    private static final int SEGMENTS = 32;
    private static final int MIN_BULGE = 60;

    @Override
    public void route(Connection conn) {
        ConnectionAnchor sourceAnchor = conn.getSourceAnchor();
        ConnectionAnchor targetAnchor = conn.getTargetAnchor();
        if (sourceAnchor == null || targetAnchor == null) {
            return;
        }
        Point start = sourceAnchor.getLocation(targetAnchor.getReferencePoint()).getCopy();
        Point end = targetAnchor.getLocation(sourceAnchor.getReferencePoint()).getCopy();
        int startDir = direction(sourceAnchor, targetAnchor.getReferencePoint(), start, end);
        int endDir = direction(targetAnchor, sourceAnchor.getReferencePoint(), end, start);
        conn.translateToRelative(start);
        conn.translateToRelative(end);

        // Control points stick out horizontally from each end, which gives the
        // "leaves the port sideways, then bends" look of the reference design.
        int bulge = Math.max(MIN_BULGE, Math.abs(end.x - start.x) / 2);
        double c1x = start.x + startDir * bulge;
        double c2x = end.x + endDir * bulge;

        PointList points = new PointList(SEGMENTS + 1);
        for (int i = 0; i <= SEGMENTS; i++) {
            double t = (double) i / SEGMENTS;
            double u = 1 - t;
            double x = u * u * u * start.x + 3 * u * u * t * c1x + 3 * u * t * t * c2x + t * t * t * end.x;
            double y = u * u * u * start.y + 3 * u * u * t * start.y + 3 * u * t * t * end.y + t * t * t * end.y;
            points.addPoint((int) Math.round(x), (int) Math.round(y));
        }
        conn.setPoints(points);
    }

    private static int direction(ConnectionAnchor anchor, Point otherReference, Point self, Point other) {
        if (anchor instanceof QBPortAnchor port) {
            return port.isRightSide(otherReference) ? 1 : -1;
        }
        // free end of a line that is still being dragged: arrive from the source's side
        return other.x >= self.x ? 1 : -1;
    }
}
