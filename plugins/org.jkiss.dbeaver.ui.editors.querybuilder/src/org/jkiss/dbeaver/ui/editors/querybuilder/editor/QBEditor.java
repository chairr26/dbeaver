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

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.gef.DefaultEditDomain;
import org.eclipse.gef.EditDomain;
import org.eclipse.gef.GraphicalViewer;
import org.eclipse.gef.commands.CommandStack;
import org.eclipse.gef.commands.CommandStackEvent;
import org.eclipse.gef.commands.CommandStackEventListener;
import org.eclipse.gef.editparts.ScalableFreeformRootEditPart;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.dnd.TextTransfer;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.*;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorSite;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.part.EditorPart;
import org.jkiss.dbeaver.Log;
import org.jkiss.dbeaver.model.DBPDataSource;
import org.jkiss.dbeaver.model.struct.DBSEntity;
import org.jkiss.dbeaver.runtime.DBWorkbench;
import org.jkiss.dbeaver.runtime.ui.UIServiceSQL;
import org.jkiss.dbeaver.ui.DBeaverIcons;
import org.jkiss.dbeaver.ui.UIIcon;
import org.jkiss.dbeaver.ui.UIUtils;
import org.jkiss.dbeaver.ui.editors.querybuilder.command.QBTableAddCommand;
import org.jkiss.dbeaver.ui.editors.querybuilder.dnd.TableDropTargetListener;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBQueryModel;
import org.jkiss.dbeaver.ui.editors.querybuilder.model.QBTable;
import org.jkiss.dbeaver.ui.editors.querybuilder.sql.QBSQLGenerator;

/**
 * The Visual Query Builder editor: a GEF canvas on the left (tables, columns
 * with checkboxes, drag-to-join - see the {@code part}/{@code policy}/{@code
 * figures} packages) and, on the right, a live SQL preview plus WHERE and
 * ORDER BY tabs. Opened either from the Database Navigator context menu (see
 * {@link org.jkiss.dbeaver.ui.editors.querybuilder.navigator.OpenQueryBuilderHandler})
 * or by dragging further tables onto an already-open canvas.
 */
public class QBEditor extends EditorPart {

    private static final Log log = Log.getLog(QBEditor.class);

    public static final String ID = "org.jkiss.dbeaver.ui.editors.querybuilder.editor.QBEditor";

    private QBQueryModel queryModel;
    private QBGraphicalViewer viewer;
    private StyledText sqlPreviewText;
    private QBWherePanel wherePanel;
    private QBOrderByPanel orderByPanel;
    private Button distinctButton;
    private Spinner limitSpinner;
    private Label warningLabel;
    private QBFieldsPanel fieldsPanel;

    @Override
    public void init(IEditorSite site, IEditorInput input) throws PartInitException {
        if (!(input instanceof QBEditorInput qbInput)) {
            throw new PartInitException("Unsupported editor input: " + input);
        }
        setSite(site);
        setInput(input);
        setPartName(input.getName());

        DBPDataSource dataSource = qbInput.getDataSourceContainer().getDataSource();
        if (dataSource == null) {
            throw new PartInitException("Data source is not connected");
        }
        queryModel = new QBQueryModel(dataSource);
    }

    @Override
    public void createPartControl(Composite parent) {
        SashForm mainSash = new SashForm(parent, SWT.HORIZONTAL);

        createCanvas(mainSash);
        createRightPanel(mainSash);

        mainSash.setWeights(65, 35);

        loadInitialEntities();
        refreshAll();
    }

    private void createCanvas(Composite parent) {
        Composite canvasComposite = new Composite(parent, SWT.NONE);
        canvasComposite.setLayout(new GridLayout(1, false));

        createToolbar(canvasComposite);

        // canvas on top, result columns strip underneath
        SashForm canvasSash = new SashForm(canvasComposite, SWT.VERTICAL);
        canvasSash.setLayoutData(new GridData(GridData.FILL, GridData.FILL, true, true));

        EditDomain editDomain = new DefaultEditDomain(null);
        viewer = new QBGraphicalViewer(this);
        viewer.createControl(canvasSash);
        editDomain.addViewer(viewer);

        fieldsPanel = new QBFieldsPanel(canvasSash, queryModel, () -> viewer.getEditDomain().getCommandStack());
        canvasSash.setWeights(78, 22);

        viewer.setRootEditPart(new ScalableFreeformRootEditPart());
        viewer.setEditPartFactory(new QBEditPartFactory());
        viewer.setContents(queryModel);
        viewer.addDropTargetListener(new TableDropTargetListener(viewer));

        viewer.getEditDomain().getCommandStack().addCommandStackEventListener(new CommandStackEventListener() {
            @Override
            public void stackChanged(CommandStackEvent event) {
                // POST_MASK is a bit mask covering execute, undo and redo - every
                // finished change (e.g. ticking a column) refreshes the SQL at once
                if ((event.getDetail() & CommandStack.POST_MASK) != 0) {
                    refreshAll();
                }
            }
        });
    }

    private void createToolbar(Composite parent) {
        Label hint = new Label(parent, SWT.NONE);
        hint.setText("Drag tables from the Database Navigator onto the canvas, tick the columns to select, "
            + "and drag from one column to another to create a JOIN.");
        hint.setLayoutData(new GridData(GridData.FILL, GridData.CENTER, true, false));
    }

    private void createRightPanel(Composite parent) {
        Composite right = new Composite(parent, SWT.NONE);
        right.setLayout(new GridLayout(1, false));

        Composite optionsBar = new Composite(right, SWT.NONE);
        optionsBar.setLayoutData(new GridData(GridData.FILL, GridData.CENTER, true, false));
        optionsBar.setLayout(new GridLayout(4, false));

        distinctButton = new Button(optionsBar, SWT.CHECK);
        distinctButton.setText("DISTINCT");
        distinctButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                queryModel.setDistinct(distinctButton.getSelection());
                refreshSQLPreview();
            }
        });

        Label limitLabel = new Label(optionsBar, SWT.NONE);
        limitLabel.setText("Limit rows:");
        limitSpinner = new Spinner(optionsBar, SWT.BORDER);
        limitSpinner.setMinimum(0);
        limitSpinner.setMaximum(1_000_000);
        limitSpinner.setSelection(0);
        limitSpinner.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                int value = limitSpinner.getSelection();
                queryModel.setLimit(value > 0 ? value : null);
                refreshSQLPreview();
            }
        });

        CTabFolder tabs = new CTabFolder(right, SWT.BOTTOM);
        tabs.setLayoutData(new GridData(GridData.FILL, GridData.FILL, true, true));

        CTabItem sqlTab = new CTabItem(tabs, SWT.NONE);
        sqlTab.setText("SQL Preview");
        sqlTab.setControl(createSQLPreview(tabs));

        CTabItem whereTab = new CTabItem(tabs, SWT.NONE);
        whereTab.setText("WHERE");
        wherePanel = new QBWherePanel(tabs, queryModel, this::refreshSQLPreview);
        whereTab.setControl(wherePanel);

        CTabItem orderTab = new CTabItem(tabs, SWT.NONE);
        orderTab.setText("ORDER BY");
        orderByPanel = new QBOrderByPanel(tabs, queryModel, this::refreshSQLPreview);
        orderTab.setControl(orderByPanel);

        tabs.setSelection(sqlTab);
    }

    private Control createSQLPreview(Composite parent) {
        Composite composite = new Composite(parent, SWT.NONE);
        composite.setLayout(new GridLayout(1, false));

        warningLabel = new Label(composite, SWT.WRAP);
        warningLabel.setForeground(composite.getDisplay().getSystemColor(SWT.COLOR_DARK_YELLOW));
        GridData warningData = new GridData(GridData.FILL, GridData.CENTER, true, false);
        warningData.exclude = true;
        warningLabel.setLayoutData(warningData);
        warningLabel.setVisible(false);

        sqlPreviewText = new StyledText(composite, SWT.BORDER | SWT.MULTI | SWT.WRAP | SWT.V_SCROLL | SWT.READ_ONLY);
        sqlPreviewText.setFont(JFaceResources.getFont(JFaceResources.TEXT_FONT));
        sqlPreviewText.setLayoutData(new GridData(GridData.FILL, GridData.FILL, true, true));

        Composite buttons = new Composite(composite, SWT.NONE);
        buttons.setLayoutData(new GridData(GridData.END, GridData.CENTER, true, false));
        GridLayout buttonsLayout = new GridLayout(2, false);
        buttonsLayout.marginWidth = 0;
        buttonsLayout.horizontalSpacing = 8;
        buttons.setLayout(buttonsLayout);

        QBPillButton[] copyButton = new QBPillButton[1];
        copyButton[0] = new QBPillButton(buttons, "Copy SQL", DBeaverIcons.getImage(UIIcon.COPY), false, () -> {
            UIUtils.setClipboardContents(
                getSite().getShell().getDisplay(), TextTransfer.getInstance(), sqlPreviewText.getText());
            copyButton[0].flashText("Copied!");
        });
        new QBPillButton(buttons, "Open in SQL Editor  \u2192", null, true, this::openInSQLEditor);

        return composite;
    }

    private void openInSQLEditor() {
        QBEditorInput input = (QBEditorInput) getEditorInput();
        UIServiceSQL serviceSQL = DBWorkbench.getService(UIServiceSQL.class);
        if (serviceSQL == null) {
            log.warn("UIServiceSQL is not available - cannot open a SQL editor");
            return;
        }
        serviceSQL.openSQLConsole(
            input.getDataSourceContainer(),
            null,
            null,
            "Query Builder",
            sqlPreviewText.getText());
    }

    private void loadInitialEntities() {
        QBEditorInput input = (QBEditorInput) getEditorInput();
        // Lay the initial tables out in a grid so they don't pile on top of
        // each other when a whole schema was opened at once.
        int index = 0;
        for (DBSEntity entity : input.getInitialEntities()) {
            int x = 20 + (index % 4) * 260;
            int y = 20 + (index / 4) * 320;
            QBTableAddCommand command = new QBTableAddCommand(
                queryModel, entity, new org.eclipse.draw2d.geometry.Point(x, y));
            viewer.getEditDomain().getCommandStack().execute(command);
            index++;
        }
        // Opening the editor is not an undoable user action.
        viewer.getEditDomain().getCommandStack().flush();
    }

    private void refreshAll() {
        refreshSQLPreview();
        if (fieldsPanel != null && !fieldsPanel.isDisposed()) {
            fieldsPanel.rebuild();
        }
        if (wherePanel != null && !wherePanel.isDisposed()) {
            wherePanel.rebuild();
        }
        if (orderByPanel != null && !orderByPanel.isDisposed()) {
            orderByPanel.rebuild();
        }
    }

    private void refreshSQLPreview() {
        if (sqlPreviewText != null && !sqlPreviewText.isDisposed()) {
            sqlPreviewText.setText(QBSQLGenerator.generate(queryModel));
        }
        warnAboutUnjoinedTables();
    }

    private void warnAboutUnjoinedTables() {
        // Shown inline above the SQL instead of a popup: while building a query
        // tables are routinely unjoined for a moment, so a dialog would nag.
        if (warningLabel == null || warningLabel.isDisposed()) {
            return;
        }
        boolean unjoined = queryModel.getTables().size() > 1 && !queryModel.findUnjoinedTables().isEmpty();
        String text = unjoined
            ? "\u26A0 Some tables are not joined - every row of them will be combined with every row of the rest."
            : "";
        if (!text.equals(warningLabel.getText())) {
            warningLabel.setText(text);
            ((GridData) warningLabel.getLayoutData()).exclude = !unjoined;
            warningLabel.setVisible(unjoined);
            warningLabel.getParent().layout(true, true);
        }
    }

    @Override
    public void setFocus() {
        if (viewer != null) {
            viewer.getControl().setFocus();
        }
    }

    @Override
    public void doSave(IProgressMonitor monitor) {
        // A query builder document has no file of its own to save to in this
        // first iteration - "Open in SQL Editor" is the supported way to turn
        // it into something that can be saved as a .sql script.
    }

    @Override
    public void doSaveAs() {
        // not supported - see doSave()
    }

    @Override
    public boolean isDirty() {
        return false;
    }

    @Override
    public boolean isSaveAsAllowed() {
        return false;
    }

    public QBQueryModel getQueryModel() {
        return queryModel;
    }
}
