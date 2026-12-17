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

import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.FreeformLayout;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.MarginBorder;
import org.eclipse.gef.EditPolicy;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;
import org.jkiss.dbeaver.ui.editors.querybuilder.policy.QBDiagramLayoutEditPolicy;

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
        Figure figure = new Figure();
        figure.setLayoutManager(new FreeformLayout());
        figure.setBorder(new MarginBorder(4));
        return figure;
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
}
