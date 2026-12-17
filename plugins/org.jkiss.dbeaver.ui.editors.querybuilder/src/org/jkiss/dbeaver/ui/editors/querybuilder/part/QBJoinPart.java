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

import org.eclipse.draw2d.ConnectionLocator;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.MouseEvent;
import org.eclipse.draw2d.MouseListener;
import org.eclipse.gef.EditPolicy;
import org.eclipse.gef.editparts.AbstractConnectionEditPart;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Menu;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBJoinDeleteCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBJoinTypeChangeCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBJoinConnection;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBJoinLabelFigure;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBStyle;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoin;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoinType;
import org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBJoinEditPolicy;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The connection line drawn between two {@link QBColumnPart}s, with the
 * floating "INNER [x]" badge ({@link QBJoinLabelFigure}) at its midpoint -
 * clicking the badge's type label pops up a menu to change the JOIN type,
 * clicking the "x" deletes the join. This matches the interaction shown in
 * the feature's reference screenshot.
 */
public class QBJoinPart extends AbstractConnectionEditPart implements PropertyChangeListener {

    private QBJoinLabelFigure labelFigure;

    public QBJoin getJoin() {
        return (QBJoin) getModel();
    }

    @Override
    public void activate() {
        super.activate();
        getJoin().addPropertyChangeListener(this);
    }

    @Override
    public void deactivate() {
        getJoin().removePropertyChangeListener(this);
        super.deactivate();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        refreshVisuals();
    }

    @Override
    protected IFigure createFigure() {
        QBJoinConnection connection = new QBJoinConnection();

        labelFigure = new QBJoinLabelFigure();
        connection.add(labelFigure, new ConnectionLocator(connection, ConnectionLocator.MIDDLE));

        labelFigure.getCloseButton().addMouseListener(new MouseListener.Stub() {
            @Override
            public void mousePressed(MouseEvent me) {
                getViewer().getEditDomain().getCommandStack()
                    .execute(new QBJoinDeleteCommand(getQueryModel(), getJoin()));
                me.consume();
            }
        });
        labelFigure.getTypeLabel().addMouseListener(new MouseListener.Stub() {
            @Override
            public void mousePressed(MouseEvent me) {
                showJoinTypeMenu();
                me.consume();
            }
        });
        return connection;
    }

    public org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel getQueryModel() {
        // Connection edit parts are registered as children of the diagram's root
        // content edit part, so walking up getParent() reaches QBDiagramPart just
        // like it does for QBTablePart/QBColumnPart; fall back to asking the
        // viewer directly in case a future GEF version changes that.
        for (org.eclipse.gef.EditPart part = this; part != null; part = part.getParent()) {
            if (part instanceof QBDiagramPart diagramPart) {
                return diagramPart.getQueryModel();
            }
        }
        Object contents = getViewer().getRootEditPart().getContents().getModel();
        if (contents instanceof org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel model) {
            return model;
        }
        throw new IllegalStateException("Query model not reachable from join part");
    }

    private void showJoinTypeMenu() {
        MenuManager menuManager = new MenuManager();
        for (QBJoinType type : QBJoinType.values()) {
            menuManager.add(new Action(type.getShortLabel()) {
                @Override
                public void run() {
                    getViewer().getEditDomain().getCommandStack()
                        .execute(new QBJoinTypeChangeCommand(getJoin(), type));
                }
            });
        }
        Menu swtMenu = menuManager.createContextMenu(getViewer().getControl());
        swtMenu.setVisible(true);
    }

    @Override
    protected void createEditPolicies() {
        installEditPolicy(EditPolicy.CONNECTION_ROLE, new QBJoinEditPolicy());
    }

    @Override
    protected void refreshVisuals() {
        boolean keyBased = getJoin().isKeyBased();
        labelFigure.setJoinType(getJoin().getJoinType());
        labelFigure.setKeyBased(keyBased);
        // joins without a declared key are drawn dashed amber as a gentle hint
        QBJoinConnection connection = (QBJoinConnection) getFigure();
        connection.setForegroundColor(keyBased ? QBStyle.LINK : QBStyle.LINK_NO_KEY);
        connection.setLineStyle(keyBased ? SWT.LINE_SOLID : SWT.LINE_DASH);
    }
}
