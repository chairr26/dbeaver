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

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.*;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.UIUtils;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBColumn;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBOrderItem;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;

import java.util.ArrayList;
import java.util.List;

/**
 * The "ORDER BY" tab: one row per {@link QBOrderItem}, each with a column
 * picker and an ASC/DESC toggle.
 */
public class QBOrderByPanel extends Composite {

    private final QBQueryModel model;
    private final Runnable onChange;
    private final Composite rowsContainer;

    public QBOrderByPanel(@NotNull Composite parent, @NotNull QBQueryModel model, @NotNull Runnable onChange) {
        super(parent, SWT.NONE);
        this.model = model;
        this.onChange = onChange;
        setLayout(new GridLayout(1, false));

        rowsContainer = new Composite(this, SWT.NONE);
        rowsContainer.setLayoutData(new GridData(GridData.FILL, GridData.FILL, true, true));
        rowsContainer.setLayout(new GridLayout(3, false));

        Button addButton = new Button(this, SWT.PUSH);
        addButton.setText("Add sort column");
        addButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                addItem();
            }
        });

        rebuild();
    }

    private void addItem() {
        List<QBColumn> allColumns = getAllColumns();
        if (allColumns.isEmpty()) {
            UIUtils.showMessageBox(getShell(), "No columns", "Add at least one table to the canvas first", SWT.ICON_INFORMATION);
            return;
        }
        model.addOrderItem(new QBOrderItem(allColumns.getFirst()));
        rebuild();
        onChange.run();
    }

    @NotNull
    private List<QBColumn> getAllColumns() {
        List<QBColumn> result = new ArrayList<>();
        for (QBTable table : model.getTables()) {
            result.addAll(table.getColumns());
        }
        return result;
    }

    public void rebuild() {
        for (Control child : rowsContainer.getChildren()) {
            child.dispose();
        }
        List<QBColumn> allColumns = getAllColumns();
        for (QBOrderItem item : model.getOrderItems()) {
            createRow(item, allColumns);
        }
        rowsContainer.layout(true, true);
        rowsContainer.getParent().layout(true, true);
    }

    private void createRow(@NotNull QBOrderItem item, @NotNull List<QBColumn> allColumns) {
        Combo columnCombo = new Combo(rowsContainer, SWT.READ_ONLY);
        for (QBColumn c : allColumns) {
            columnCombo.add(c.toString());
        }
        columnCombo.select(allColumns.indexOf(item.getColumn()));
        columnCombo.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                item.setColumn(allColumns.get(columnCombo.getSelectionIndex()));
                onChange.run();
            }
        });

        Combo directionCombo = new Combo(rowsContainer, SWT.READ_ONLY);
        directionCombo.setItems("ASC", "DESC");
        directionCombo.select(item.isDescending() ? 1 : 0);
        directionCombo.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                item.setDescending(directionCombo.getSelectionIndex() == 1);
                onChange.run();
            }
        });

        Button removeButton = new Button(rowsContainer, SWT.PUSH);
        removeButton.setText("\u2715");
        removeButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                model.removeOrderItem(item);
                rebuild();
                onChange.run();
            }
        });
    }
}
