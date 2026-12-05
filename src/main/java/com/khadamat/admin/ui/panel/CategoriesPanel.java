/*
 * Projet : KHADAMAT
 * Fichier : CategoriesPanel.java
 * Description : Ecran des categories : liste, creation, modification, activation et desactivation
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.CategoryView;
import com.khadamat.admin.service.CategoryService;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.ui.component.Dialogs;
import com.khadamat.admin.ui.component.EntityTableModel;
import com.khadamat.admin.ui.component.EntityTableModel.Column;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.Messages;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class CategoriesPanel extends JPanel implements Refreshable {

    private final transient CategoryService service;
    private final long adminId;
    private final EntityTableModel<CategoryView> model = new EntityTableModel<>(List.of(
            new Column<CategoryView>("ID", CategoryView::id),
            new Column<CategoryView>(Messages.get("cat.name_fr"), CategoryView::nameFr),
            new Column<CategoryView>(Messages.get("cat.name_ar"), c -> c.nameAr() == null ? "" : c.nameAr()),
            new Column<CategoryView>(Messages.get("cat.description"), c -> c.description() == null ? "" : c.description()),
            new Column<CategoryView>(Messages.get("cat.icon"), c -> c.icon() == null ? "" : c.icon()),
            new Column<CategoryView>(Messages.get("cat.active"),
                    c -> Messages.get(c.active() ? "common.yes" : "common.no")),
            new Column<CategoryView>(Messages.get("cat.services"), CategoryView::serviceCount)));
    private final JTable table = new JTable(model);
    private final JTextField nameFr = new JTextField(20);
    private final JTextField nameAr = new JTextField(20);
    private final JTextField description = new JTextField(30);
    private final JTextField icon = new JTextField(14);
    private final JButton addButton = new JButton(Messages.get("cat.add"));
    private final JButton saveButton = new JButton(Messages.get("cat.save"));
    private final JButton toggleButton = new JButton(Messages.get("cat.toggle"));
    private final JButton clearButton = new JButton(Messages.get("cat.clear"));
    private final JLabel statusLabel = new JLabel(" ");

    public CategoriesPanel(CategoryService service, long adminId) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.adminId = adminId;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(Theme.ROW_HEIGHT);
        add(new JScrollPane(table), BorderLayout.CENTER);

        nameAr.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder(Messages.get("cat.form")));
        form.add(new JLabel(Messages.get("cat.name_fr")));
        form.add(nameFr);
        form.add(new JLabel(Messages.get("cat.name_ar")));
        form.add(nameAr);
        form.add(new JLabel(Messages.get("cat.description")));
        form.add(description);
        form.add(new JLabel(Messages.get("cat.icon")));
        form.add(icon);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(saveButton);
        buttons.add(toggleButton);
        buttons.add(clearButton);
        buttons.add(statusLabel);
        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });
        addButton.addActionListener(e -> run(() -> service.create(adminId, nameFr.getText(), nameAr.getText(),
                description.getText(), icon.getText()), true));
        saveButton.addActionListener(e -> {
            CategoryView c = selected();
            if (c != null) {
                run(() -> service.update(adminId, c.id(), nameFr.getText(), nameAr.getText(), description.getText(),
                        icon.getText()), false);
            }
        });
        toggleButton.addActionListener(e -> toggle());
        clearButton.addActionListener(e -> {
            table.clearSelection();
            clearForm();
        });
        updateButtons();
    }

    @Override
    public void refresh() {
        statusLabel.setText(Messages.get("common.loading"));
        Async.run(service::list, rows -> {
            model.setRows(rows);
            statusLabel.setText(Messages.format("cat.count", rows.size()));
            fillForm();
        }, error -> {
            statusLabel.setText(" ");
            Dialogs.error(this, error);
        });
    }

    private CategoryView selected() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : model.rowAt(table.convertRowIndexToModel(viewRow));
    }

    private void fillForm() {
        CategoryView c = selected();
        if (c != null) {
            nameFr.setText(c.nameFr());
            nameAr.setText(c.nameAr() == null ? "" : c.nameAr());
            description.setText(c.description() == null ? "" : c.description());
            icon.setText(c.icon() == null ? "" : c.icon());
        }
        updateButtons();
    }

    private void clearForm() {
        nameFr.setText("");
        nameAr.setText("");
        description.setText("");
        icon.setText("");
        updateButtons();
    }

    private void updateButtons() {
        boolean has = selected() != null;
        saveButton.setEnabled(has);
        toggleButton.setEnabled(has);
    }

    private void toggle() {
        CategoryView c = selected();
        if (c == null) {
            return;
        }
        boolean activate = !c.active();
        String message = activate ? Messages.format("cat.confirm.activate", c.nameFr())
                : Messages.format("cat.confirm.deactivate", c.nameFr(), c.serviceCount());
        if (Dialogs.confirm(this, message)) {
            run(() -> service.setActive(adminId, c.id(), activate), false);
        }
    }

    private void run(Runnable action, boolean clearAfter) {
        Async.run(() -> {
            action.run();
            return Boolean.TRUE;
        }, ok -> {
            if (clearAfter) {
                clearForm();
            }
            refresh();
        }, error -> Dialogs.error(this, error));
    }
}
