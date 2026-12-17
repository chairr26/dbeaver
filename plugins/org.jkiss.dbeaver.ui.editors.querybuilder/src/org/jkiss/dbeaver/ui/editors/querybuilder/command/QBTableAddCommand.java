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

import org.eclipse.draw2d.geometry.Point;
import org.eclipse.gef.commands.Command;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.DBException;
import org.jkiss.dbeaver.Log;
import org.jkiss.dbeaver.model.runtime.DBRProgressMonitor;
import org.jkiss.dbeaver.model.struct.DBSEntity;
import org.jkiss.dbeaver.ui.UIUtils;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;

import java.lang.reflect.InvocationTargetException;

/**
 * Drops a table/view onto the canvas - either dragged from the Database
 * Navigator (see org.jkiss.dbeaver.ui.editors.querybuilder.dnd.TableDropTargetListener)
 * or picked from the "Add table" dialog.
 */
public class QBTableAddCommand extends Command {

    private static final Log log = Log.getLog(QBTableAddCommand.class);

    private final QBQueryModel model;
    private final DBSEntity entity;
    private final Point location;
    private QBTable table;

    public QBTableAddCommand(@NotNull QBQueryModel model, @NotNull DBSEntity entity, @NotNull Point location) {
        super("Add table");
        this.model = model;
        this.entity = entity;
        this.location = location;
    }

    @Override
    public void execute() {
        if (table == null) {
            table = new QBTable(entity, model.generateAlias(entity));
            table.setLocation(location);
            try {
                UIUtils.runInProgressService(monitor -> loadColumns(monitor));
            } catch (InvocationTargetException e) {
                log.error("Error loading attributes of " + entity.getName(), e.getTargetException());
            } catch (InterruptedException e) {
                // ignore - user cancelled
            }
        }
        model.addTable(table);
    }

    private void loadColumns(DBRProgressMonitor monitor) {
        try {
            table.loadColumns(monitor);
        } catch (DBException e) {
            log.error("Error loading attributes of " + entity.getName(), e);
        }
    }

    @Override
    public void undo() {
        model.removeTable(table);
    }

    @Override
    public void redo() {
        model.addTable(table);
    }

    @NotNull
    public QBTable getTable() {
        return table;
    }
}
