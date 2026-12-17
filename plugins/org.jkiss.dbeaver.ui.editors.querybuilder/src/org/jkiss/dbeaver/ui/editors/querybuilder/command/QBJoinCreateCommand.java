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
import org.jkiss.code.Nullable;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoin;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoinType;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;

/**
 * Creates a new JOIN edge after the user drags a connection from one column
 * figure to another.
 * <p>
 * This follows the standard two-phase GEF "create connection" idiom (see
 * org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBColumnConnectionEditPolicy):
 * the same mutable command instance is first returned from
 * {@code getConnectionCreateCommand} with only the source column known, flows
 * through {@code CreateConnectionRequest#getStartCommand()}, and is completed
 * with the target column once the user releases the mouse over it.
 * <p>
 * Whether the pair is actually key-based is determined by the edit policy
 * *before* {@link #setTarget} is called (it shows the "no key found"
 * confirmation dialog there) - this command itself only stores the verdict,
 * it never pops up UI, so the actual model mutation stays unit-testable.
 */
public class QBJoinCreateCommand extends Command {

    private final QBQueryModel model;
    private final QBColumn source;
    private QBColumn target;
    private QBJoinType joinType = QBJoinType.INNER;
    private boolean keyBased;
    private QBJoin join;

    public QBJoinCreateCommand(@NotNull QBQueryModel model, @NotNull QBColumn source) {
        super("Create join");
        this.model = model;
        this.source = source;
    }

    @NotNull
    public QBColumn getSource() {
        return source;
    }

    public void setTarget(@NotNull QBColumn target, @NotNull QBJoinType joinType, boolean keyBased) {
        this.target = target;
        this.joinType = joinType;
        this.keyBased = keyBased;
    }

    @Nullable
    public QBColumn getTarget() {
        return target;
    }

    @Override
    public boolean canExecute() {
        if (target == null) {
            // still in the "drag started, not yet dropped" phase - GEF needs this
            // to stay true so the rubber-band feedback line keeps being drawn
            return true;
        }
        if (source.getTable() == target.getTable()) {
            return false;
        }
        return model.findJoinBetween(source.getTable(), target.getTable()) == null;
    }

    @Override
    public void execute() {
        join = new QBJoin(source.getTable(), target.getTable(), source, target);
        join.setJoinType(joinType);
        join.setKeyBased(keyBased);
        model.addJoin(join);
    }

    @Override
    public void undo() {
        model.removeJoin(join);
    }

    @Override
    public void redo() {
        model.addJoin(join);
    }
}
