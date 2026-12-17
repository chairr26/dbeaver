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
package org.jkiss.dbeaver.ui.editors.querybuilder.dnd;

import org.eclipse.gef.EditPartViewer;
import org.eclipse.gef.Request;
import org.eclipse.gef.RequestConstants;
import org.eclipse.gef.dnd.AbstractTransferDropTargetListener;
import org.eclipse.gef.requests.CreateRequest;
import org.eclipse.gef.requests.CreationFactory;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.model.DBPNamedObject;
import org.jkiss.dbeaver.model.struct.DBSEntity;
import org.jkiss.dbeaver.model.struct.DBSObject;
import org.jkiss.dbeaver.model.struct.DBSObjectContainer;
import org.jkiss.dbeaver.model.runtime.DBRProgressMonitor;
import org.jkiss.dbeaver.model.runtime.DBRRunnableWithResult;
import org.jkiss.dbeaver.ui.UIUtils;
import org.jkiss.dbeaver.ui.dnd.DatabaseObjectTransfer;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Lets the user drag one or more tables/views from the Database Navigator and
 * drop them onto the Query Builder canvas, exactly like
 * org.jkiss.dbeaver.ui.editors.erd.dnd.NodeDropTargetListener does for the ER
 * Diagram editor - the dropped objects are resolved to {@link DBSEntity}
 * instances and wrapped in a {@code CreateRequest} that
 * {@link org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBDiagramLayoutEditPolicy}
 * turns into {@code QBTableAddCommand}s.
 */
public class TableDropTargetListener extends AbstractTransferDropTargetListener {

    public TableDropTargetListener(@NotNull EditPartViewer viewer) {
        super(viewer, DatabaseObjectTransfer.getInstance());
    }

    @Override
    protected void updateTargetRequest() {
        // nothing extra to refresh between drag-over events
    }

    @Override
    protected Request createTargetRequest() {
        CreateRequest request = new CreateRequest();
        request.setFactory(new CreationFactory() {
            @Override
            public Object getNewObject() {
                Collection<DBPNamedObject> objects = DatabaseObjectTransfer.getInstance().getObject();
                if (objects == null) {
                    return null;
                }
                DBRRunnableWithResult<List<DBSEntity>> collector = new DBRRunnableWithResult<>() {
                    @Override
                    public void run(DBRProgressMonitor monitor) {
                        result = resolveEntities(monitor, objects);
                    }
                };
                try {
                    UIUtils.runInProgressService(collector);
                } catch (InvocationTargetException | InterruptedException e) {
                    // best-effort: if metadata can't be read right now, simply drop nothing
                }
                return collector.getResult();
            }

            @Override
            public Object getObjectType() {
                return RequestConstants.REQ_CREATE;
            }
        });
        request.setLocation(getDropLocation());
        return request;
    }

    @NotNull
    private static List<DBSEntity> resolveEntities(
        @NotNull DBRProgressMonitor monitor,
        @NotNull Collection<DBPNamedObject> objects
    ) {
        List<DBSEntity> result = new ArrayList<>();
        for (DBPNamedObject object : objects) {
            if (object instanceof DBSEntity entity) {
                result.add(entity);
            } else if (object instanceof DBSObjectContainer container) {
                // A whole schema/catalog was dropped - pull in every table/view it
                // directly contains rather than silently ignoring the drop.
                try {
                    for (DBSObject child : org.jkiss.utils.CommonUtils.safeCollection(
                        container.getChildren(monitor))
                    ) {
                        if (child instanceof DBSEntity entity) {
                            result.add(entity);
                        }
                    }
                } catch (Exception e) {
                    // ignore - partial result is still useful
                }
            }
        }
        return result;
    }
}
