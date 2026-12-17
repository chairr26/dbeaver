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

import org.eclipse.draw2d.geometry.Point;
import org.eclipse.gef.commands.Command;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;

/**
 * Free-form drag of a table box on the canvas. Purely cosmetic - never affects
 * the generated SQL - but still goes through the command stack so Ctrl+Z also
 * undoes accidental drags.
 */
public class QBTableMoveCommand extends Command {

    private final QBTable table;
    private final Point oldLocation;
    private final Point newLocation;

    public QBTableMoveCommand(@NotNull QBTable table, @NotNull Point oldLocation, @NotNull Point newLocation) {
        super("Move table");
        this.table = table;
        this.oldLocation = oldLocation;
        this.newLocation = newLocation;
    }

    @Override
    public void execute() {
        table.setLocation(newLocation);
    }

    @Override
    public void undo() {
        table.setLocation(oldLocation);
    }

    @Override
    public void redo() {
        table.setLocation(newLocation);
    }
}
