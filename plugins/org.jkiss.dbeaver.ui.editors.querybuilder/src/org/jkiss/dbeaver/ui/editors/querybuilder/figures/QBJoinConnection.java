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

import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.PolylineConnection;
import org.eclipse.swt.SWT;

/**
 * Join line: antialiased, rounded, drawn along the points produced by
 * {@link QBCurveRouter}.
 */
public class QBJoinConnection extends PolylineConnection {

    public QBJoinConnection() {
        setLineWidth(2);
        setForegroundColor(QBStyle.LINK);
    }

    @Override
    protected void outlineShape(Graphics g) {
        g.setAntialias(SWT.ON);
        g.setLineCap(SWT.CAP_ROUND);
        g.setLineJoin(SWT.JOIN_ROUND);
        super.outlineShape(g);
    }
}
