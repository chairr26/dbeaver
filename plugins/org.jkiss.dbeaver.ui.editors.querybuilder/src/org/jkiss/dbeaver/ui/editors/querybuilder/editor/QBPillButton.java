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
package org.jkiss.dbeaver.ui.editors.querybuilder.editor;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.jkiss.code.NotNull;
import org.jkiss.code.Nullable;

/**
 * A rounded, flat button drawn by hand, matching the look of the canvas
 * (native SWT buttons can't be styled). "Primary" is filled indigo,
 * otherwise it is white with an indigo outline. Hover and press are shown.
 */
public class QBPillButton extends Canvas {

    private static final Color PRIMARY = new Color(79, 70, 229);
    private static final Color PRIMARY_HOVER = new Color(67, 56, 202);
    private static final Color PRIMARY_PRESSED = new Color(55, 48, 163);
    private static final Color SECONDARY = new Color(255, 255, 255);
    private static final Color SECONDARY_HOVER = new Color(238, 240, 255);
    private static final Color SECONDARY_PRESSED = new Color(224, 227, 255);
    private static final Color SECONDARY_BORDER = new Color(199, 202, 250);
    private static final Color SECONDARY_TEXT = new Color(67, 56, 202);
    private static final Color WHITE = new Color(255, 255, 255);

    private static final int PAD_X = 16;
    private static final int PAD_Y = 7;
    private static final int ICON_GAP = 6;
    private static final int ARC = 12;

    private final boolean primary;
    private final Runnable action;
    @Nullable
    private final Image image;
    private String text;
    private boolean hover;
    private boolean pressed;

    public QBPillButton(
        @NotNull Composite parent,
        @NotNull String text,
        @Nullable Image image,
        boolean primary,
        @NotNull Runnable action
    ) {
        super(parent, SWT.DOUBLE_BUFFERED);
        this.text = text;
        this.image = image;
        this.primary = primary;
        this.action = action;
        setCursor(getDisplay().getSystemCursor(SWT.CURSOR_HAND));

        addPaintListener(e -> paint(e.gc));
        addListener(SWT.MouseEnter, e -> setHover(true));
        addListener(SWT.MouseExit, e -> {
            pressed = false;
            setHover(false);
        });
        addListener(SWT.MouseDown, e -> {
            if (e.button == 1) {
                pressed = true;
                redraw();
            }
        });
        addListener(SWT.MouseUp, this::handleMouseUp);
    }

    private void handleMouseUp(Event e) {
        boolean click = pressed && hover && e.button == 1;
        pressed = false;
        redraw();
        if (click) {
            action.run();
        }
    }

    private void setHover(boolean hover) {
        this.hover = hover;
        redraw();
    }

    public void setText(@NotNull String text) {
        this.text = text;
        getParent().layout(true, true);
        redraw();
    }

    /** Shows a short confirmation (e.g. "Copied!") and then restores the label. */
    public void flashText(@NotNull String flash) {
        String original = text;
        setText(flash);
        getDisplay().timerExec(1500, () -> {
            if (!isDisposed()) {
                setText(original);
            }
        });
    }

    @Override
    public Point computeSize(int wHint, int hHint, boolean changed) {
        GC gc = new GC(this);
        try {
            Point textSize = gc.textExtent(text);
            int width = textSize.x + PAD_X * 2;
            int height = textSize.y;
            if (image != null) {
                Rectangle imageBounds = image.getBounds();
                width += imageBounds.width + ICON_GAP;
                height = Math.max(height, imageBounds.height);
            }
            return new Point(width, height + PAD_Y * 2);
        } finally {
            gc.dispose();
        }
    }

    private void paint(GC gc) {
        Rectangle area = getClientArea();
        gc.setAntialias(SWT.ON);
        gc.setBackground(getParent().getBackground());
        gc.fillRectangle(area);

        Color fill;
        if (primary) {
            fill = pressed ? PRIMARY_PRESSED : hover ? PRIMARY_HOVER : PRIMARY;
        } else {
            fill = pressed ? SECONDARY_PRESSED : hover ? SECONDARY_HOVER : SECONDARY;
        }
        gc.setBackground(fill);
        gc.fillRoundRectangle(0, 0, area.width - 1, area.height - 1, ARC, ARC);
        if (!primary) {
            gc.setForeground(SECONDARY_BORDER);
            gc.drawRoundRectangle(0, 0, area.width - 1, area.height - 1, ARC, ARC);
        }

        Point textSize = gc.textExtent(text);
        int contentWidth = textSize.x;
        if (image != null) {
            contentWidth += image.getBounds().width + ICON_GAP;
        }
        int x = (area.width - contentWidth) / 2;
        if (image != null) {
            Rectangle imageBounds = image.getBounds();
            gc.drawImage(image, x, (area.height - imageBounds.height) / 2);
            x += imageBounds.width + ICON_GAP;
        }
        gc.setForeground(primary ? WHITE : SECONDARY_TEXT);
        gc.drawText(text, x, (area.height - textSize.y) / 2, true);
    }
}
