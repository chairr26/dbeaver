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
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoinType;

/**
 * Changes the JOIN type via the dropdown on the connection's badge
 * (INNER / LEFT / RIGHT / FULL / CROSS, with their OUTER variants).
 */
public class QBJoinTypeChangeCommand extends Command {

    private final QBJoin join;
    private final QBJoinType oldType;
    private final QBJoinType newType;

    public QBJoinTypeChangeCommand(@NotNull QBJoin join, @NotNull QBJoinType newType) {
        super("Change join type");
        this.join = join;
        this.oldType = join.getJoinType();
        this.newType = newType;
    }

    @Override
    public void execute() {
        join.setJoinType(newType);
    }

    @Override
    public void undo() {
        join.setJoinType(oldType);
    }

    @Override
    public void redo() {
        join.setJoinType(newType);
    }
}
