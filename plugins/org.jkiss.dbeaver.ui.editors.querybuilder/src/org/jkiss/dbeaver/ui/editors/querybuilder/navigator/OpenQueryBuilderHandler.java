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
package org.jkiss.dbeaver.ui.editors.querybuilder.navigator;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.handlers.HandlerUtil;
import org.jkiss.code.Nullable;
import org.jkiss.dbeaver.DBException;
import org.jkiss.dbeaver.model.DBPDataSource;
import org.jkiss.dbeaver.model.DBPDataSourceContainer;
import org.jkiss.dbeaver.model.navigator.DBNDatabaseNode;
import org.jkiss.dbeaver.model.struct.DBSObject;
import org.jkiss.dbeaver.runtime.DBWorkbench;
import org.jkiss.dbeaver.ui.UIUtils;
import org.jkiss.dbeaver.ui.editors.querybuilder.editor.QBEditor;
import org.jkiss.dbeaver.ui.editors.querybuilder.editor.QBEditorInput;
import org.jkiss.dbeaver.utils.GeneralUtils;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

/**
 * "Open Query Builder" context menu command. Works on any node of a
 * connection (the connection itself, a schema, a table...) and always opens
 * an empty canvas for that connection - the user then drags in exactly the
 * tables the query needs.
 */
public class OpenQueryBuilderHandler extends AbstractHandler {

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        ISelection selection = HandlerUtil.getCurrentSelection(event);
        if (!(selection instanceof IStructuredSelection structuredSelection) || structuredSelection.isEmpty()) {
            return null;
        }
        DBPDataSourceContainer container = getDataSourceContainer(structuredSelection.getFirstElement());
        if (container == null) {
            return null;
        }
        if (!container.isConnected()) {
            try {
                UIUtils.runInProgressService(monitor -> {
                    try {
                        container.connect(monitor, true, true);
                    } catch (DBException e) {
                        throw new InvocationTargetException(e);
                    }
                });
            } catch (InvocationTargetException e) {
                DBWorkbench.getPlatformUI().showError("Can't connect", null, e.getTargetException());
                return null;
            } catch (InterruptedException e) {
                return null;
            }
        }
        DBPDataSource dataSource = container.getDataSource();
        if (dataSource == null) {
            return null;
        }

        IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindow(event);
        try {
            window.getActivePage().openEditor(new QBEditorInput(container, List.of()), QBEditor.ID);
        } catch (PartInitException e) {
            DBWorkbench.getPlatformUI().showError("Can't open Query Builder", null, e);
        }
        return null;
    }

    @Nullable
    private static DBPDataSourceContainer getDataSourceContainer(Object element) {
        if (element instanceof DBNDatabaseNode node) {
            return node.getDataSourceContainer();
        }
        DBSObject object = GeneralUtils.adapt(element, DBSObject.class);
        if (object instanceof DBPDataSourceContainer container) {
            return container;
        }
        if (object != null && object.getDataSource() != null) {
            return object.getDataSource().getContainer();
        }
        return null;
    }
}
