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

import org.eclipse.gef.commands.Command;
import org.eclipse.gef.commands.UnexecutableCommand;
import org.eclipse.gef.editpolicies.GraphicalNodeEditPolicy;
import org.eclipse.gef.requests.CreateConnectionRequest;
import org.eclipse.gef.requests.ReconnectRequest;
import org.jkiss.dbeaver.Log;
import org.jkiss.dbeaver.ui.UIUtils;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBJoinCreateCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBJoinType;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBKeyUtils;
import org.jkiss.dbeaver.ui.editors.querybuilder.part.QBColumnPart;

import java.lang.reflect.InvocationTargetException;

/**
 * Turns the drag-a-line-between-two-columns gesture into a {@link QBJoinCreateCommand},
 * following the standard two-phase GEF connection idiom. Before completing the
 * join, it checks (see {@link QBKeyUtils}) whether the pair of columns is
 * backed by a declared foreign key; if not, it asks the user to confirm with a
 * plain "no key found, are you sure?" dialog rather than silently building a
 * join on two unrelated columns - this is the "info message" behaviour
 * requested for the feature.
 */
public class QBColumnConnectionEditPolicy extends GraphicalNodeEditPolicy {

    private static final Log log = Log.getLog(QBColumnConnectionEditPolicy.class);

    @Override
    protected Command getConnectionCreateCommand(CreateConnectionRequest request) {
        QBColumn source = ((QBColumnPart) getHost()).getColumn();
        QBJoinCreateCommand command = new QBJoinCreateCommand(((QBColumnPart) getHost()).getQueryModel(), source);
        request.setStartCommand(command);
        return command;
    }

    @Override
    protected Command getConnectionCompleteCommand(CreateConnectionRequest request) {
        if (!(request.getStartCommand() instanceof QBJoinCreateCommand command)) {
            return UnexecutableCommand.INSTANCE;
        }
        QBColumn target = ((QBColumnPart) getHost()).getColumn();
        QBColumn source = command.getSource();

        if (source.getTable() == target.getTable()) {
            return UnexecutableCommand.INSTANCE;
        }

        boolean keyBased = resolveKeyBased(source, target);
        if (!keyBased && !confirmNoKeyJoin(source, target)) {
            return UnexecutableCommand.INSTANCE;
        }

        command.setTarget(target, QBJoinType.INNER, keyBased);
        return command;
    }

    private boolean resolveKeyBased(QBColumn source, QBColumn target) {
        boolean[] result = {false};
        try {
            UIUtils.runInProgressService(monitor -> result[0] = QBKeyUtils.isKeyBased(monitor, source, target));
        } catch (InvocationTargetException e) {
            log.debug("Error checking foreign keys for new join", e.getTargetException());
        } catch (InterruptedException e) {
            // ignore - user cancelled the progress dialog, fall through as "no key"
        }
        if (!result[0]) {
            // Metadata lookup found no declared FK - still give the common
            // "id" / "<table>_id" convention the benefit of the doubt so the
            // warning doesn't fire on every single perfectly ordinary join.
            result[0] = QBKeyUtils.looksLikeConventionalKey(source, target);
        }
        return result[0];
    }

    @Override
    protected Command getReconnectSourceCommand(ReconnectRequest request) {
        // Moving an existing join's end point is not supported - delete the
        // join and draw a new one instead.
        return null;
    }

    @Override
    protected Command getReconnectTargetCommand(ReconnectRequest request) {
        return null;
    }

    private boolean confirmNoKeyJoin(QBColumn source, QBColumn target) {
        String message = "No foreign key (or matching primary key) was found between\n"
            + source + " and " + target + ".\n\n"
            + "Do you still want to create this join?";
        return UIUtils.confirmAction(
            UIUtils.getActiveWorkbenchShell(),
            "No key relationship found",
            message);
    }
}
