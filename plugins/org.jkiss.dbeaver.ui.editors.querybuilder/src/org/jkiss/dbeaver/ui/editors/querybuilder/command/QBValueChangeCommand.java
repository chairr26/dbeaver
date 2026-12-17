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

import java.util.function.Consumer;

/**
 * Undoable change of one simple value (a table alias, a column alias, an
 * aggregate function...): remembers the old value and sets it back on undo.
 */
public class QBValueChangeCommand<T> extends Command {

    private final Consumer<T> setter;
    private final T oldValue;
    private final T newValue;

    public QBValueChangeCommand(
        @NotNull String label,
        @Nullable T oldValue,
        @Nullable T newValue,
        @NotNull Consumer<T> setter
    ) {
        super(label);
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.setter = setter;
    }

    @Override
    public void execute() {
        setter.accept(newValue);
    }

    @Override
    public void undo() {
        setter.accept(oldValue);
    }
}
