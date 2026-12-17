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

import org.eclipse.swt.graphics.Color;

/**
 * Shared palette for the Query Builder canvas, so the table cards, ports,
 * join lines and badges all use one consistent set of colors.
 * SWT colors created without a device need no disposal.
 */
public final class QBStyle {

    public static final Color CANVAS_BG = new Color(241, 244, 250);
    public static final Color CANVAS_DOT = new Color(208, 214, 228);
    public static final Color CANVAS_HINT = new Color(140, 148, 168);

    public static final Color CARD_BG = new Color(255, 255, 255);
    public static final Color CARD_BORDER = new Color(222, 226, 238);
    public static final Color CARD_SHADOW = new Color(226, 230, 240);
    public static final Color HEADER_BG = new Color(79, 70, 229);
    public static final Color HEADER_TEXT = new Color(255, 255, 255);

    public static final Color COLUMN_TEXT = new Color(30, 41, 59);
    public static final Color TYPE_TEXT = new Color(148, 156, 184);

    public static final Color LINK = new Color(99, 102, 241);
    public static final Color LINK_NO_KEY = new Color(234, 140, 50);

    public static final Color BADGE_BG = new Color(238, 240, 255);
    public static final Color BADGE_BORDER = new Color(165, 170, 250);
    public static final Color BADGE_TEXT = new Color(67, 56, 202);
    public static final Color BADGE_NO_KEY_BG = new Color(255, 245, 232);
    public static final Color BADGE_NO_KEY_BORDER = new Color(248, 180, 110);
    public static final Color BADGE_NO_KEY_TEXT = new Color(180, 83, 9);

    public static final Color CLOSE_BG = new Color(253, 226, 232);
    public static final Color CLOSE_FG = new Color(225, 29, 72);
    public static final Color HEADER_CLOSE_BG = new Color(99, 91, 240);

    public static final int CARD_ARC = 14;
    public static final int CARD_MIN_WIDTH = 250;

    private QBStyle() {
    }
}
