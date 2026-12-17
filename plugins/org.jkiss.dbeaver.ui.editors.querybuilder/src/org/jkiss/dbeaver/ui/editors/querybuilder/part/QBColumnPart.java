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

import org.eclipse.draw2d.ConnectionAnchor;
import org.eclipse.draw2d.IFigure;
import org.eclipse.gef.ConnectionEditPart;
import org.eclipse.gef.DragTracker;
import org.eclipse.gef.EditPolicy;
import org.eclipse.gef.NodeEditPart;
import org.eclipse.gef.Request;
import org.eclipse.gef.tools.ConnectionDragCreationTool;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBColumnCheckCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBColumnFigure;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBPortAnchor;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoin;
import org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBColumnConnectionEditPolicy;

import java.util.ArrayList;
import java.util.List;

/**
 * One column row. Implements {@link NodeEditPart} so GEF can treat it as a
 * valid endpoint for the connection the user drags out to build a JOIN - the
 * anchor is the row's port dot (a {@link QBPortAnchor}), following the same
 * approach org.jkiss.dbeaver.ui.editors.erd.part.AttributePart uses for its
 * (visually identical) logical-FK connections.
 */
public class QBColumnPart extends QBAbstractPart implements NodeEditPart {

    public QBColumn getColumn() {
        return (QBColumn) getModel();
    }

    @Override
    protected IFigure createFigure() {
        QBColumnFigure figure = new QBColumnFigure(getColumn());
        figure.getCheckBox().addChangeListener(changeEvent -> {
            if ("selected".equals(changeEvent.getPropertyName())) {
                boolean newChecked = figure.getCheckBox().isSelected();
                if (newChecked != getColumn().isChecked()) {
                    getViewer().getEditDomain().getCommandStack()
                        .execute(new QBColumnCheckCommand(getColumn(), newChecked));
                }
            }
        });
        return figure;
    }

    /**
     * Dragging from a column row draws a JOIN line to another column (instead
     * of selecting/moving the row). Tables are moved by dragging their title.
     */
    @Override
    public DragTracker getDragTracker(Request request) {
        return new ConnectionDragCreationTool();
    }

    /**
     * Re-reads the joins that start or end at this column (called by
     * {@link QBDiagramPart} whenever joins are added or removed).
     */
    public void refreshJoins() {
        refreshSourceConnections();
        refreshTargetConnections();
        ((QBColumnFigure) getFigure()).getPort().setConnected(
            !getModelSourceConnections().isEmpty() || !getModelTargetConnections().isEmpty());
    }

    @Override
    protected void createEditPolicies() {
        installEditPolicy(EditPolicy.GRAPHICAL_NODE_ROLE, new QBColumnConnectionEditPolicy());
    }

    @Override
    protected List<QBJoin> getModelSourceConnections() {
        List<QBJoin> result = new ArrayList<>();
        for (QBJoin join : getQueryModel().getJoins()) {
            if (join.getSourceColumn() == getColumn()) {
                result.add(join);
            }
        }
        return result;
    }

    @Override
    protected List<QBJoin> getModelTargetConnections() {
        List<QBJoin> result = new ArrayList<>();
        for (QBJoin join : getQueryModel().getJoins()) {
            if (join.getTargetColumn() == getColumn()) {
                result.add(join);
            }
        }
        return result;
    }

    @Override
    protected void refreshVisuals() {
        ((QBColumnFigure) getFigure()).getCheckBox().setSelected(getColumn().isChecked());
    }

    @Override
    public ConnectionAnchor getSourceConnectionAnchor(ConnectionEditPart connection) {
        return new QBPortAnchor((QBColumnFigure) getFigure());
    }

    @Override
    public ConnectionAnchor getSourceConnectionAnchor(Request request) {
        return new QBPortAnchor((QBColumnFigure) getFigure());
    }

    @Override
    public ConnectionAnchor getTargetConnectionAnchor(ConnectionEditPart connection) {
        return new QBPortAnchor((QBColumnFigure) getFigure());
    }

    @Override
    public ConnectionAnchor getTargetConnectionAnchor(Request request) {
        return new QBPortAnchor((QBColumnFigure) getFigure());
    }
}
