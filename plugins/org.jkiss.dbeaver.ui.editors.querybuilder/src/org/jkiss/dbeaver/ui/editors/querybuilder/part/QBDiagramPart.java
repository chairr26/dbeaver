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

import org.eclipse.draw2d.ConnectionLayer;
import org.eclipse.draw2d.IFigure;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPolicy;
import org.eclipse.gef.LayerConstants;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBCanvasFigure;
import org.jkiss.dbeaver.ui.editors.querybuilder.figures.QBCurveRouter;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBModelObject;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;
import org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBDiagramLayoutEditPolicy;

import java.beans.PropertyChangeEvent;
import java.util.List;

/**
 * Root edit part for the whole canvas: a free-form surface holding one
 * {@link QBTablePart} per placed table. Connections (joins) are not children
 * of this part - like any GEF diagram, they are discovered through
 * {@code getModelSourceConnections()} / {@code getModelTargetConnections()} on
 * the column parts that are their actual endpoints (see {@link QBColumnPart}).
 */
public class QBDiagramPart extends QBAbstractPart {

    @Override
    protected IFigure createFigure() {
        // Must be a FreeformLayer (QBCanvasFigure is one): inside a
        // ScalableFreeformRootEditPart a plain Figure gets zero size, so every
        // table box would be clipped away and nothing could be dropped.
        return new QBCanvasFigure();
    }

    @Override
    public void activate() {
        super.activate();
        // all join lines (and the line shown while dragging a new one) are curves
        ConnectionLayer connectionLayer = (ConnectionLayer) getLayer(LayerConstants.CONNECTION_LAYER);
        connectionLayer.setConnectionRouter(new QBCurveRouter());
    }

    @Override
    protected void refreshVisuals() {
        ((QBCanvasFigure) getFigure()).setEmpty(getQueryModel().getTables().isEmpty());
    }

    public QBQueryModel getQueryModel() {
        return (QBQueryModel) getModel();
    }

    @Override
    protected List<QBTable> getModelChildren() {
        return getQueryModel().getTables();
    }

    @Override
    protected void createEditPolicies() {
        installEditPolicy(EditPolicy.LAYOUT_ROLE, new QBDiagramLayoutEditPolicy());
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        super.propertyChange(evt);
        if (QBModelObject.PROP_CHILD.equals(evt.getPropertyName())) {
            // Joins live in the query model but are drawn from the column parts
            // at their ends, so those parts must be told to re-read them.
            refreshJoinConnections();
        }
    }

    private void refreshJoinConnections() {
        for (Object tablePart : getChildren()) {
            for (Object columnPart : ((EditPart) tablePart).getChildren()) {
                if (columnPart instanceof QBColumnPart part) {
                    part.refreshJoins();
                }
            }
        }
    }
}
