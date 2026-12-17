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
package org.jkiss.dbeaver.ui.editors.querybuilder.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Base class for all Query Builder model objects taking part in the GEF event
 * handling framework (mirrors org.jkiss.dbeaver.model.erd.ERDObject, which this
 * module intentionally does not depend on in order to keep the query model free
 * of ERD's virtual foreign key persistence semantics).
 */
public abstract class QBModelObject {

    public static final String PROP_CHILD = "CHILD";
    public static final String PROP_INPUT = "INPUT";
    public static final String PROP_OUTPUT = "OUTPUT";
    public static final String PROP_LOCATION = "LOCATION";
    public static final String PROP_CHECKED = "CHECKED";
    public static final String PROP_JOIN_TYPE = "JOIN_TYPE";
    public static final String PROP_CONDITION = "CONDITION";
    public static final String PROP_ORDER = "ORDER";

    private transient PropertyChangeSupport listeners;

    public void addPropertyChangeListener(PropertyChangeListener l) {
        if (listeners == null) {
            listeners = new PropertyChangeSupport(this);
        }
        listeners.addPropertyChangeListener(l);
    }

    public void removePropertyChangeListener(PropertyChangeListener l) {
        if (listeners != null) {
            listeners.removePropertyChangeListener(l);
        }
    }

    public void firePropertyChange(String prop, Object oldValue, Object newValue) {
        if (listeners != null) {
            listeners.firePropertyChange(prop, oldValue, newValue);
        }
    }
}
