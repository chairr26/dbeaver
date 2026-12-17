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
package org.jkiss.dbeaver.ui.editors.querybuilder.command;

import org.eclipse.gef.commands.Command;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;

/**
 * Toggles the SELECT-list checkbox of a single column
 * (org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBColumnFigure), reusing
 * the same CustomCheckBoxFigure widget the ER Diagram editor already uses for
 * its own per-attribute checkboxes.
 */
public class QBColumnCheckCommand extends Command {

    private final QBColumn column;
    private final boolean newValue;

    public QBColumnCheckCommand(@NotNull QBColumn column, boolean newValue) {
        super("Toggle column");
        this.column = column;
        this.newValue = newValue;
    }

    @Override
    public void execute() {
        column.setChecked(newValue);
    }

    @Override
    public void undo() {
        column.setChecked(!newValue);
    }

    @Override
    public void redo() {
        column.setChecked(newValue);
    }
}
