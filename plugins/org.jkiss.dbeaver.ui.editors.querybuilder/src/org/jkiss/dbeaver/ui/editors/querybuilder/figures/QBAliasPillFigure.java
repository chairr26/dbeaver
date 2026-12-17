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
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.swt.SWT;
import org.jkiss.code.Nullable;

/**
 * Small pill next to the table name in a card header: shows "AS" (no alias
 * yet) or "AS c" (alias set). Clicking it lets the user edit the alias.
 */
public class QBAliasPillFigure extends Label {

    public QBAliasPillFigure() {
        super("AS");
        setForegroundColor(QBStyle.HEADER_TEXT);
        setBorder(new MarginBorder(1, 7, 1, 7));
        setCursor(Cursors.HAND);
        setToolTip(new Label("Set a table alias"));
    }

    public void setAlias(@Nullable String alias) {
        setText(alias == null ? "AS" : "AS " + alias);
    }

    @Override
    protected void paintFigure(Graphics g) {
        Rectangle r = getBounds().getCopy();
        r.width -= 1;
        r.height -= 1;
        g.setAntialias(SWT.ON);
        g.setBackgroundColor(QBStyle.HEADER_CLOSE_BG);
        g.fillRoundRectangle(r, r.height, r.height);
        super.paintFigure(g);
    }
}
