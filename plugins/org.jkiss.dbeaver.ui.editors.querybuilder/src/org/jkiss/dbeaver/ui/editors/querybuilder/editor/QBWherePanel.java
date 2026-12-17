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
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.*;
import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ui.UIUtils;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * The "WHERE" tab: one row per {@link QBCondition}, each with a column
 * picker, operator, value (and a second value for BETWEEN), and an AND/OR
 * conjunction with the row above it. Deliberately built out of plain rows of
 * widgets (rather than an SWT Table with TableEditors) to keep this
 * contribution's first iteration simple to read and to maintain.
 */
public class QBWherePanel extends Composite {

    private final QBQueryModel model;
    private final Runnable onChange;
    private final Composite rowsContainer;

    public QBWherePanel(@NotNull Composite parent, @NotNull QBQueryModel model, @NotNull Runnable onChange) {
        super(parent, SWT.NONE);
        this.model = model;
        this.onChange = onChange;
        setLayout(new GridLayout(1, false));

        rowsContainer = new Composite(this, SWT.NONE);
        rowsContainer.setLayoutData(new GridData(GridData.FILL, GridData.FILL, true, true));
        rowsContainer.setLayout(new GridLayout(6, false));

        Button addButton = new Button(this, SWT.PUSH);
        addButton.setText("Add condition");
        addButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                addCondition();
            }
        });

        rebuild();
    }

    private void addCondition() {
        List<QBColumn> allColumns = getAllColumns();
        if (allColumns.isEmpty()) {
            UIUtils.showMessageBox(getShell(), "No columns", "Add at least one table to the canvas first", SWT.ICON_INFORMATION);
            return;
        }
        model.addCondition(new QBCondition(allColumns.getFirst()));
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

    /**
     * Re-creates every row widget from the current model state. Simple and
     * robust (no incremental widget diffing to get wrong), and WHERE clauses
     * rarely have more than a handful of conditions, so the cost is irrelevant.
     */
    public void rebuild() {
        for (Control child : rowsContainer.getChildren()) {
            child.dispose();
        }
        List<QBColumn> allColumns = getAllColumns();
        List<QBCondition> conditions = model.getConditions();
        for (int i = 0; i < conditions.size(); i++) {
            createRow(conditions.get(i), i > 0, allColumns);
        }
        rowsContainer.layout(true, true);
        rowsContainer.getParent().layout(true, true);
    }

    private void createRow(@NotNull QBCondition condition, boolean showConjunction, @NotNull List<QBColumn> allColumns) {
        Combo conjunctionCombo = new Combo(rowsContainer, SWT.READ_ONLY);
        conjunctionCombo.setItems("AND", "OR");
        conjunctionCombo.select(condition.getConjunction() == QBCondition.Conjunction.AND ? 0 : 1);
        conjunctionCombo.setEnabled(showConjunction);
        if (!showConjunction) {
            conjunctionCombo.setVisible(false);
        }
        conjunctionCombo.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                condition.setConjunction(conjunctionCombo.getSelectionIndex() == 0
                    ? QBCondition.Conjunction.AND : QBCondition.Conjunction.OR);
                onChange.run();
            }
        });

        Combo columnCombo = new Combo(rowsContainer, SWT.READ_ONLY);
        for (QBColumn c : allColumns) {
            columnCombo.add(c.toString());
        }
        columnCombo.select(allColumns.indexOf(condition.getColumn()));
        columnCombo.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                condition.setColumn(allColumns.get(columnCombo.getSelectionIndex()));
                onChange.run();
            }
        });

        Combo operatorCombo = new Combo(rowsContainer, SWT.READ_ONLY);
        for (QBConditionOperator op : QBConditionOperator.values()) {
            operatorCombo.add(op.getSqlKeyword());
        }
        operatorCombo.select(condition.getOperator().ordinal());

        Text valueText = new Text(rowsContainer, SWT.BORDER);
        valueText.setLayoutData(new GridData(GridData.FILL, GridData.CENTER, true, false));
        valueText.setText(condition.getValue() == null ? "" : condition.getValue());
        valueText.setEnabled(condition.getOperator().needsValue());

        Text value2Text = new Text(rowsContainer, SWT.BORDER);
        value2Text.setLayoutData(new GridData(GridData.FILL, GridData.CENTER, true, false));
        value2Text.setText(condition.getValue2() == null ? "" : condition.getValue2());
        value2Text.setEnabled(condition.getOperator().isSecondValueNeeded());
        value2Text.setVisible(condition.getOperator().isSecondValueNeeded());

        operatorCombo.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                QBConditionOperator op = QBConditionOperator.values()[operatorCombo.getSelectionIndex()];
                condition.setOperator(op);
                valueText.setEnabled(op.needsValue());
                value2Text.setEnabled(op.isSecondValueNeeded());
                value2Text.setVisible(op.isSecondValueNeeded());
                onChange.run();
            }
        });
        ModifyListener valueListener = e -> {
            condition.setValue(valueText.getText());
            condition.setValue2(value2Text.getText());
            onChange.run();
        };
        valueText.addModifyListener(valueListener);
        value2Text.addModifyListener(valueListener);

        Button removeButton = new Button(rowsContainer, SWT.PUSH);
        removeButton.setText("\u2715");
        removeButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                model.removeCondition(condition);
                rebuild();
                onChange.run();
            }
        });
    }
}
