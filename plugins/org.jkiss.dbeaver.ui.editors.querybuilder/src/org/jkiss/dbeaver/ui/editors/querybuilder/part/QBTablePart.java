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
package org.jkiss.dbeaver.ui.editors.querybuilder.part;

import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.MouseEvent;
import org.eclipse.draw2d.MouseListener;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPolicy;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBTableRemoveCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBTableFigure;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;
import org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBTableEditPolicy;

import java.util.List;

/**
 * The box for one {@link QBTable} - title bar plus one {@link QBColumnPart}
 * per column. Its on-canvas position is taken straight from
 * {@code QBTable#getLocation()}, and dragging it issues a
 * {@code QBTableMoveCommand} through {@link QBDiagramPart}'s XY layout policy.
 */
public class QBTablePart extends QBAbstractPart {

    @Override
    protected IFigure createFigure() {
        QBTableFigure figure = new QBTableFigure(getTable().getAliasOrName());
        figure.getCloseButton().addMouseListener(new MouseListener.Stub() {
            @Override
            public void mousePressed(MouseEvent me) {
                getViewer().getEditDomain().getCommandStack()
                    .execute(new QBTableRemoveCommand(getQueryModel(), getTable()));
                me.consume();
            }
        });
        return figure;
    }

    public QBTable getTable() {
        return (QBTable) getModel();
    }

    @Override
    protected List<QBColumn> getModelChildren() {
        return getTable().getColumns();
    }

    @Override
    protected void createEditPolicies() {
        installEditPolicy(EditPolicy.COMPONENT_ROLE, new QBTableEditPolicy());
    }

    @Override
    protected void refreshVisuals() {
        ((QBTableFigure) getFigure()).setTitle(getTable().getAliasOrName());
        Point location = getTable().getLocation();
        Rectangle bounds = new Rectangle(location.x, location.y, -1, -1);
        ((org.eclipse.gef.GraphicalEditPart) getParent()).setLayoutConstraint(this, getFigure(), bounds);
    }

    @Override
    protected void addChildVisual(EditPart childEditPart, int index) {
        IFigure childFigure = ((QBColumnPart) childEditPart).getFigure();
        ((QBTableFigure) getFigure()).getColumnsPane().add(childFigure, index);
    }

    @Override
    protected void removeChildVisual(EditPart childEditPart) {
        IFigure childFigure = ((QBColumnPart) childEditPart).getFigure();
        ((QBTableFigure) getFigure()).getColumnsPane().remove(childFigure);
    }
}
