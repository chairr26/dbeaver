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

/**
 * Removes a join - triggered either by pressing Delete with the connection
 * selected, or by the red "x" button drawn next to its join-type badge (see
 * org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBJoinLabelFigure), which
 * mirrors the close button shown in the reference screenshot.
 */
public class QBJoinDeleteCommand extends Command {

    private final QBQueryModel model;
    private final QBJoin join;

    public QBJoinDeleteCommand(@NotNull QBQueryModel model, @NotNull QBJoin join) {
        super("Delete join");
        this.model = model;
        this.join = join;
    }

    @Override
    public void execute() {
        model.removeJoin(join);
    }

    @Override
    public void undo() {
        model.addJoin(join);
    }

    @Override
    public void redo() {
        model.removeJoin(join);
    }
}
