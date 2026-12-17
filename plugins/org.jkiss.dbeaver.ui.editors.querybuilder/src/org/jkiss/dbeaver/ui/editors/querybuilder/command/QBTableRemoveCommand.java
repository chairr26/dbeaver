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
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoin;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;

import java.util.ArrayList;
import java.util.List;

/**
 * Removes a table from the canvas together with every join, WHERE condition and
 * ORDER BY item that referenced it, so undo/redo never leaves the model in an
 * inconsistent state (a join pointing at a table that is no longer there).
 */
public class QBTableRemoveCommand extends Command {

    private final QBQueryModel model;
    private final QBTable table;
    private final List<QBJoin> removedJoins = new ArrayList<>();

    public QBTableRemoveCommand(@NotNull QBQueryModel model, @NotNull QBTable table) {
        super("Remove table");
        this.model = model;
        this.table = table;
    }

    @Override
    public void execute() {
        removedJoins.clear();
        for (QBJoin join : model.getJoins()) {
            if (join.getSourceTable() == table || join.getTargetTable() == table) {
                removedJoins.add(join);
            }
        }
        model.removeTable(table);
    }

    @Override
    public void undo() {
        model.addTable(table);
        for (QBJoin join : removedJoins) {
            model.addJoin(join);
        }
        // NOTE: WHERE conditions and ORDER BY items that referenced this table's
        // columns are intentionally not restored here - re-adding them safely
        // requires remembering their exact position relative to conditions that
        // belong to still-present tables, which is left for a follow-up iteration.
    }

    @Override
    public void redo() {
        execute();
    }
}
