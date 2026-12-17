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
import org.jkiss.dbeaver.DBException;
import org.jkiss.dbeaver.Log;
import org.jkiss.dbeaver.model.DBPDataSourceContainer;
import org.jkiss.dbeaver.model.struct.DBSEntity;
import org.jkiss.dbeaver.model.struct.DBSObject;
import org.jkiss.dbeaver.model.struct.DBSObjectContainer;
import org.jkiss.dbeaver.runtime.DBWorkbench;
import org.jkiss.dbeaver.ui.UIUtils;
import org.jkiss.dbeaver.ui.editors.querybuilder.editor.QBEditor;
import org.jkiss.dbeaver.ui.editors.querybuilder.editor.QBEditorInput;
import org.jkiss.dbeaver.utils.GeneralUtils;
import org.jkiss.utils.CommonUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * "Open Query Builder" context menu command - takes the selected table(s) (or
 * a whole schema/catalog) in the Database Navigator and opens a fresh
 * {@link QBEditor} with them already placed on the canvas, the same way
 * org.jkiss.dbeaver.ui.editors.erd.navigator.ViewDiagramHandler opens an ER
 * Diagram for a selection.
 */
public class OpenQueryBuilderHandler extends AbstractHandler {

    private static final Log log = Log.getLog(OpenQueryBuilderHandler.class);

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        ISelection selection = HandlerUtil.getCurrentSelection(event);
        if (!(selection instanceof IStructuredSelection structuredSelection)) {
            return null;
        }

        List<DBSEntity> entities = new ArrayList<>();
        Set<DBPDataSourceContainer> containers = new LinkedHashSet<>();

        for (Object item : structuredSelection.toList()) {
            DBSObject object = GeneralUtils.adapt(item, DBSEntity.class);
            if (object instanceof DBSEntity entity) {
                entities.add(entity);
                containers.add(entity.getDataSource().getContainer());
                continue;
            }
            object = GeneralUtils.adapt(item, DBSObjectContainer.class);
            if (object instanceof DBSObjectContainer container) {
                try {
                    for (DBSObject child : CommonUtils.safeCollection(
                        container.getChildren(new org.jkiss.dbeaver.model.runtime.VoidProgressMonitor()))
                    ) {
                        if (child instanceof DBSEntity entity) {
                            entities.add(entity);
                            containers.add(entity.getDataSource().getContainer());
                        }
                    }
                } catch (DBException e) {
                    log.error("Error reading container contents for Query Builder", e);
                }
            }
        }

        if (entities.isEmpty()) {
            return null;
        }
        if (containers.size() > 1) {
            UIUtils.showMessageBox(
                HandlerUtil.getActiveShell(event),
                "Multiple data sources",
                "The Query Builder can only build a query against a single data source at a time. "
                    + "Please select tables from one connection.",
                org.eclipse.swt.SWT.ICON_WARNING);
            return null;
        }

        DBPDataSourceContainer container = containers.iterator().next();
        IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindow(event);
        try {
            window.getActivePage().openEditor(new QBEditorInput(container, entities), QBEditor.ID);
        } catch (PartInitException e) {
            DBWorkbench.getPlatformUI().showError("Can't open Query Builder", null, e);
        }
        return null;
    }
}
