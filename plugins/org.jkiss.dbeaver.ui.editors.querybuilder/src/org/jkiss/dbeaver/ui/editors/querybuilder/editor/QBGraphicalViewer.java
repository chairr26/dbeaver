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

import org.eclipse.gef.ui.parts.ScrollingGraphicalViewer;
import org.jkiss.code.NotNull;

/**
 * Thin typed wrapper around the plain GEF viewer so edit parts can reach back
 * to the owning {@link QBEditor} (e.g. to trigger a SQL preview refresh)
 * without a static registry.
 */
public class QBGraphicalViewer extends ScrollingGraphicalViewer {

    private final QBEditor editor;

    public QBGraphicalViewer(@NotNull QBEditor editor) {
        this.editor = editor;
    }

    @NotNull
    public QBEditor getEditor() {
        return editor;
    }
}
