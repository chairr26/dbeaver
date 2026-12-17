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
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.window.Window;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBTableRemoveCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBValueChangeCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBTableFigure;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;
import org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBTableEditPolicy;

import java.util.List;
import java.util.regex.Pattern;

/**
 * The box for one {@link QBTable} - title bar plus one {@link QBColumnPart}
 * per column. Its on-canvas position is taken straight from
 * {@code QBTable#getLocation()}, and dragging it issues a
 * {@code QBTableMoveCommand} through {@link QBDiagramPart}'s XY layout policy.
 */
public class QBTablePart extends QBAbstractPart {

    private static final Pattern ALIAS_PATTERN = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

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
        figure.getAliasButton().addMouseListener(new MouseListener.Stub() {
            @Override
            public void mousePressed(MouseEvent me) {
                me.consume();
                editAlias();
            }
        });
        return figure;
    }

    private void editAlias() {
        QBTable table = getTable();
        String entityName = table.getEntity().getName();
        InputDialog dialog = new InputDialog(
            getViewer().getControl().getShell(),
            "Table alias",
            "Alias for " + entityName + " (leave empty to use the table name):",
            table.getAliasOrName().equals(entityName) ? "" : table.getAliasOrName(),
            this::validateAlias);
        if (dialog.open() != Window.OK) {
            return;
        }
        String newAlias = dialog.getValue().trim();
        if (newAlias.isEmpty()) {
            newAlias = entityName;
        }
        if (!newAlias.equals(table.getAlias())) {
            getViewer().getEditDomain().getCommandStack().execute(
                new QBValueChangeCommand<>("Change table alias", table.getAlias(), newAlias, table::setAlias));
        }
    }

    private String validateAlias(String text) {
        String alias = text.trim();
        String candidate = alias.isEmpty() ? getTable().getEntity().getName() : alias;
        if (!alias.isEmpty() && !ALIAS_PATTERN.matcher(alias).matches()) {
            return "Use letters, digits and underscores only, starting with a letter or underscore";
        }
        for (QBTable other : getQueryModel().getTables()) {
            if (other != getTable() && other.getAliasOrName().equalsIgnoreCase(candidate)) {
                return "\"" + candidate + "\" is already used by another table on the canvas";
            }
        }
        return null;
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
        QBTable table = getTable();
        String entityName = table.getEntity().getName();
        String alias = table.getAliasOrName().equals(entityName) ? null : table.getAliasOrName();
        ((QBTableFigure) getFigure()).setTitle(entityName, alias);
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
