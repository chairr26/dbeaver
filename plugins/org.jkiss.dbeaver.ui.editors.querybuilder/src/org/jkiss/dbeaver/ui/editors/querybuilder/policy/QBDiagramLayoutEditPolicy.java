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
package org.jkiss.dbeaver.ui.editors.querybuilder.policy;

import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPolicy;
import org.eclipse.gef.commands.Command;
import org.eclipse.gef.commands.CompoundCommand;
import org.eclipse.gef.editpolicies.NonResizableEditPolicy;
import org.eclipse.gef.editpolicies.XYLayoutEditPolicy;
import org.eclipse.gef.requests.ChangeBoundsRequest;
import org.eclipse.gef.requests.CreateRequest;
import org.jkiss.dbeaver.model.struct.DBSEntity;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBTableAddCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBTableMoveCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;
import org.jkiss.dbeaver.ui.editors.querybuilder.part.QBDiagramPart;

import java.util.Collection;
import java.util.List;

/**
 * Handles free-form move of table boxes and dropping new tables onto the
 * canvas (either dragged from the Database Navigator through
 * org.jkiss.dbeaver.ui.editors.querybuilder.dnd.TableDropTargetListener, or
 * via the editor's "Add table" toolbar action).
 */
public class QBDiagramLayoutEditPolicy extends XYLayoutEditPolicy {

    @Override
    protected EditPolicy createChildEditPolicy(EditPart child) {
        // Table boxes size themselves to their columns, so they can be moved
        // but not resized. Without a child policy they could not be dragged.
        return new NonResizableEditPolicy();
    }

    @Override
    protected Command createChangeConstraintCommand(ChangeBoundsRequest request, EditPart child, Object constraint) {
        if (!(child.getModel() instanceof QBTable table) || !(constraint instanceof Rectangle rect)) {
            return null;
        }
        Point oldLocation = table.getLocation();
        return new QBTableMoveCommand(table, oldLocation, new Point(rect.x, rect.y));
    }

    @Override
    protected Command getCreateCommand(CreateRequest request) {
        QBQueryModel model = ((QBDiagramPart) getHost()).getQueryModel();
        Object newObject = request.getNewObject();
        // getConstraintFor() turns the mouse position into canvas coordinates,
        // taking zoom and scrolling into account
        Point location = request.getLocation() != null
            ? ((Rectangle) getConstraintFor(request)).getLocation()
            : new Point(20, 20);

        if (newObject instanceof DBSEntity entity) {
            return new QBTableAddCommand(model, entity, location);
        }
        if (newObject instanceof Collection<?> entities) {
            CompoundCommand compound = new CompoundCommand("Add tables");
            int offset = 0;
            for (Object o : entities) {
                if (o instanceof DBSEntity entity) {
                    compound.add(new QBTableAddCommand(model, entity, location.getTranslated(offset, offset)));
                    offset += 24;
                }
            }
            return compound.isEmpty() ? null : compound;
        }
        return null;
    }

    @Override
    protected Command getDeleteDependantCommand(org.eclipse.gef.Request request) {
        return null;
    }
}
