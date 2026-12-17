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

import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPartViewer;
import org.eclipse.gef.editparts.AbstractGraphicalEditPart;
import org.jkiss.dbeaver.ui.editors.querybuilder.editor.QBGraphicalViewer;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBModelObject;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Common plumbing for every Query Builder edit part: registers itself as a
 * listener on its {@link QBModelObject} model while active and refreshes on
 * any change (mirrors org.jkiss.dbeaver.ui.editors.erd.part.PropertyAwarePart,
 * trimmed down to what this simpler editor actually needs).
 */
public abstract class QBAbstractPart extends AbstractGraphicalEditPart implements PropertyChangeListener {

    @Override
    public void activate() {
        super.activate();
        ((QBModelObject) getModel()).addPropertyChangeListener(this);
    }

    @Override
    public void deactivate() {
        ((QBModelObject) getModel()).removePropertyChangeListener(this);
        super.deactivate();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (QBModelObject.PROP_CHILD.equals(evt.getPropertyName())) {
            refreshChildren();
        }
        refreshVisuals();
    }

    public QBQueryModel getQueryModel() {
        for (EditPart part = this; part != null; part = part.getParent()) {
            if (part instanceof QBDiagramPart diagramPart) {
                return diagramPart.getQueryModel();
            }
        }
        throw new IllegalStateException("QBDiagramPart must be the root edit part");
    }

    protected QBGraphicalViewer getQBViewer() {
        EditPartViewer viewer = getViewer();
        return viewer instanceof QBGraphicalViewer qbViewer ? qbViewer : null;
    }
}
