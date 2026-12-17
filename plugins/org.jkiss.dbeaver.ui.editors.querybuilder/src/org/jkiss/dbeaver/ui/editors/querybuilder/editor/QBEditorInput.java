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

import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IPersistableElement;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.model.DBPDataSourceContainer;
import org.jkiss.dbeaver.model.struct.DBSEntity;

import java.util.List;

/**
 * Editor input for a fresh Query Builder document. Intentionally lightweight
 * (plain {@link IEditorInput}, not DBeaver's heavier "entity editor"
 * framework) since a query builder document isn't really an editor *on* a
 * single database object the way a table/view editor is - it is its own
 * transient, in-memory query, scoped to one data source.
 */
public class QBEditorInput implements IEditorInput, IAdaptable {

    private final DBPDataSourceContainer dataSourceContainer;
    private final List<DBSEntity> initialEntities;

    public QBEditorInput(@NotNull DBPDataSourceContainer dataSourceContainer, @NotNull List<DBSEntity> initialEntities) {
        this.dataSourceContainer = dataSourceContainer;
        this.initialEntities = initialEntities;
    }

    @NotNull
    public DBPDataSourceContainer getDataSourceContainer() {
        return dataSourceContainer;
    }

    @NotNull
    public List<DBSEntity> getInitialEntities() {
        return initialEntities;
    }

    @Override
    public boolean exists() {
        return true;
    }

    @Override
    public ImageDescriptor getImageDescriptor() {
        return null;
    }

    @Override
    public String getName() {
        return "Query Builder: " + dataSourceContainer.getName();
    }

    @Override
    public IPersistableElement getPersistable() {
        return null;
    }

    @Override
    public String getToolTipText() {
        return "Visual Query Builder for " + dataSourceContainer.getName();
    }

    @Override
    public <T> T getAdapter(Class<T> adapter) {
        if (adapter.isInstance(dataSourceContainer)) {
            return adapter.cast(dataSourceContainer);
        }
        return null;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof QBEditorInput other)) {
            return false;
        }
        // Each query builder instance is its own independent document, even
        // against the same data source - never coalesce two tabs into one.
        return this == other;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}
