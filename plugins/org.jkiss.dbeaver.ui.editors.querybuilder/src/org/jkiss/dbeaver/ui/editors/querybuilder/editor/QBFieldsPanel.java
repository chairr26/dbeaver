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

import org.eclipse.gef.commands.CommandStack;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.window.Window;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBColumnCheckCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBValueChangeCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBAggregateFunction;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;
import org.jkiss.utils.CommonUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * The strip under the canvas showing the query's result columns, left to
 * right, as an empty result grid (headers only, no data) - so the user sees
 * the shape of the result while building. Clicking a header offers: rename
 * the output column (AS), apply an aggregate, or remove it from the query.
 */
public class QBFieldsPanel extends Composite {

    private static final Pattern ALIAS_PATTERN = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    private final QBQueryModel model;
    private final Supplier<CommandStack> commandStack;
    private final StackLayout stack;
    private final Composite stackHolder;
    private final Label emptyLabel;
    private final Table grid;
    /** Columns currently shown in the grid, in display order. */
    private final List<QBColumn> shownColumns = new ArrayList<>();
    private boolean rebuilding;
    private boolean reorderPending;

    public QBFieldsPanel(
        @NotNull Composite parent,
        @NotNull QBQueryModel model,
        @NotNull Supplier<CommandStack> commandStack
    ) {
        super(parent, SWT.NONE);
        this.model = model;
        this.commandStack = commandStack;
        GridLayout layout = new GridLayout(1, false);
        layout.marginHeight = 4;
        layout.marginWidth = 0;
        setLayout(layout);

        Label title = new Label(this, SWT.NONE);
        title.setText("Result columns  -  drag a header left or right to change the order, click it to rename, aggregate or remove");

        stackHolder = new Composite(this, SWT.NONE);
        stackHolder.setLayoutData(new GridData(GridData.FILL, GridData.FILL, true, true));
        stack = new StackLayout();
        stackHolder.setLayout(stack);

        emptyLabel = new Label(stackHolder, SWT.CENTER);
        emptyLabel.setText("\n\nTick columns on the canvas to add them to the query");

        grid = new Table(stackHolder, SWT.BORDER | SWT.H_SCROLL | SWT.FULL_SELECTION);
        grid.setHeaderVisible(true);
        grid.setLinesVisible(true);

        rebuild();
    }

    public void rebuild() {
        if (grid.isDisposed()) {
            return;
        }
        rebuilding = true;
        grid.setRedraw(false);
        try {
            for (TableColumn column : grid.getColumns()) {
                column.dispose();
            }
            shownColumns.clear();
            shownColumns.addAll(model.getSelectedColumns());
            for (QBColumn column : shownColumns) {
                addGridColumn(column.getTable(), column);
            }
            stack.topControl = shownColumns.isEmpty() ? emptyLabel : grid;
            stackHolder.layout();
        } finally {
            grid.setRedraw(true);
            rebuilding = false;
        }
    }

    /**
     * SWT sends one Move event per shifted header, so the new order is read
     * once, after the drag has finished, and applied as one undoable step.
     */
    private void scheduleReorder() {
        if (rebuilding || reorderPending) {
            return;
        }
        reorderPending = true;
        getDisplay().asyncExec(() -> {
            reorderPending = false;
            if (grid.isDisposed()) {
                return;
            }
            int[] order = grid.getColumnOrder();
            List<QBColumn> newOrder = new ArrayList<>(order.length);
            for (int index : order) {
                newOrder.add(shownColumns.get(index));
            }
            if (!newOrder.equals(shownColumns)) {
                commandStack.get().execute(new QBValueChangeCommand<>(
                    "Reorder result columns", new ArrayList<>(shownColumns), newOrder, model::setSelectOrder));
            }
        });
    }

    private void addGridColumn(@NotNull QBTable table, @NotNull QBColumn column) {
        TableColumn gridColumn = new TableColumn(grid, SWT.LEFT);
        gridColumn.setText(getHeaderText(column));
        gridColumn.setToolTipText(table.getAliasOrName() + "." + column.getName()
            + "  (" + CommonUtils.notEmpty(column.getAttribute().getTypeName()) + ")");
        gridColumn.pack();
        gridColumn.setWidth(Math.max(gridColumn.getWidth() + 16, 120));
        gridColumn.setMoveable(true);
        gridColumn.addListener(SWT.Move, e -> scheduleReorder());
        gridColumn.addListener(SWT.Selection, e -> showColumnMenu(column));
    }

    @NotNull
    private static String getHeaderText(@NotNull QBColumn column) {
        String name = CommonUtils.isEmpty(column.getOutputAlias()) ? column.getName() : column.getOutputAlias();
        QBAggregateFunction fn = column.getAggregateFunction();
        if (fn != QBAggregateFunction.NONE && CommonUtils.isEmpty(column.getOutputAlias())) {
            return fn.name().replace('_', ' ') + "(" + name + ")";
        }
        return name;
    }

    private void showColumnMenu(@NotNull QBColumn column) {
        Menu menu = new Menu(grid);

        MenuItem rename = new MenuItem(menu, SWT.PUSH);
        rename.setText("Rename column (AS)...");
        rename.addListener(SWT.Selection, e -> renameColumn(column));

        MenuItem aggregateItem = new MenuItem(menu, SWT.CASCADE);
        aggregateItem.setText("Aggregate");
        Menu aggregateMenu = new Menu(menu);
        aggregateItem.setMenu(aggregateMenu);
        for (QBAggregateFunction fn : QBAggregateFunction.values()) {
            MenuItem item = new MenuItem(aggregateMenu, SWT.RADIO);
            item.setText(fn == QBAggregateFunction.NONE ? "None" : fn.name().replace('_', ' '));
            item.setSelection(fn == column.getAggregateFunction());
            item.addListener(SWT.Selection, e -> {
                if (item.getSelection() && fn != column.getAggregateFunction()) {
                    commandStack.get().execute(new QBValueChangeCommand<>(
                        "Change aggregate", column.getAggregateFunction(), fn, column::setAggregateFunction));
                }
            });
        }

        new MenuItem(menu, SWT.SEPARATOR);

        MenuItem remove = new MenuItem(menu, SWT.PUSH);
        remove.setText("Remove from query");
        remove.addListener(SWT.Selection, e -> commandStack.get().execute(new QBColumnCheckCommand(column, false)));

        menu.setLocation(getDisplay().getCursorLocation());
        menu.setVisible(true);
    }

    private void renameColumn(@NotNull QBColumn column) {
        InputDialog dialog = new InputDialog(
            getShell(),
            "Rename result column",
            "Name for " + column + " in the result (leave empty to keep \"" + column.getName() + "\"):",
            CommonUtils.notEmpty(column.getOutputAlias()),
            text -> text.isBlank() || ALIAS_PATTERN.matcher(text.trim()).matches()
                ? null
                : "Use letters, digits and underscores only, starting with a letter or underscore");
        if (dialog.open() != Window.OK) {
            return;
        }
        String alias = dialog.getValue().trim();
        String newAlias = alias.isEmpty() ? null : alias;
        if (!CommonUtils.equalObjects(newAlias, column.getOutputAlias())) {
            commandStack.get().execute(new QBValueChangeCommand<>(
                "Rename result column", column.getOutputAlias(), newAlias, column::setOutputAlias));
        }
    }
}
