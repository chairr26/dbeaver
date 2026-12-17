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
package org.jkiss.dbeaver.ui.editors.querybuilder.editor;

import org.eclipse.gef.EditPart;
import org.eclipse.gef.EditPartFactory;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoin;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;
import org.jkiss.dbeaver.ui.editors.querybuilder.part.QBColumnPart;
import org.jkiss.dbeaver.ui.editors.querybuilder.part.QBDiagramPart;
import org.jkiss.dbeaver.ui.editors.querybuilder.part.QBJoinPart;
import org.jkiss.dbeaver.ui.editors.querybuilder.part.QBTablePart;

/**
 * Maps {@link QBQueryModel} objects to their edit parts.
 */
public class QBEditPartFactory implements EditPartFactory {

    @Override
    public EditPart createEditPart(EditPart context, Object model) {
        EditPart part;
        if (model instanceof QBQueryModel) {
            part = new QBDiagramPart();
        } else if (model instanceof QBTable) {
            part = new QBTablePart();
        } else if (model instanceof QBColumn) {
            part = new QBColumnPart();
        } else if (model instanceof QBJoin) {
            part = new QBJoinPart();
        } else {
            throw new IllegalArgumentException("Unsupported query builder model object: " + model);
        }
        part.setModel(model);
        return part;
    }
}
