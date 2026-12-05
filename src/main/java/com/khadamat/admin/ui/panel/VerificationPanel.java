/*
 * Projet : KHADAMAT
 * Fichier : VerificationPanel.java
 * Description : Ecran des demandes de verification : liste, detail avec CIN, approbation et refus
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.VerificationView;
import com.khadamat.admin.service.VerificationService;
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
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class VerificationPanel extends JPanel implements Refreshable {

    private final transient VerificationService service;
    private final long adminId;
    private final EntityTableModel<VerificationView> model = new EntityTableModel<>(List.of(
            new Column<VerificationView>(Messages.get("verif.col.name"), VerificationView::fullName),
            new Column<VerificationView>(Messages.get("verif.col.business"), VerificationView::businessName),
            new Column<VerificationView>(Messages.get("verif.col.city"), VerificationView::city),
            new Column<VerificationView>(Messages.get("verif.col.phone"), VerificationView::phone)));
    private final JTable table = new JTable(model);
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel nameValue = new JLabel("-");
    private final JLabel businessValue = new JLabel("-");
    private final JLabel emailValue = new JLabel("-");
    private final JLabel cinValue = new JLabel("-");
    private final JButton refreshButton = new JButton(Messages.get("common.refresh"));
    private final JButton approveButton = new JButton(Messages.get("verif.approve"));
    private final JButton rejectButton = new JButton(Messages.get("verif.reject"));

    public VerificationPanel(VerificationService service, long adminId) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.adminId = adminId;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(refreshButton);
        top.add(statusLabel);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(Theme.ROW_HEIGHT);

        JPanel detail = new JPanel(new GridLayout(0, 1, 4, 4));
        detail.setBorder(BorderFactory.createTitledBorder(Messages.get("verif.detail")));
        detail.add(new JLabel(Messages.get("verif.field.name")));
        detail.add(nameValue);
        detail.add(new JLabel(Messages.get("verif.field.business")));
        detail.add(businessValue);
        detail.add(new JLabel(Messages.get("verif.field.email")));
        detail.add(emailValue);
        detail.add(new JLabel(Messages.get("verif.field.cin")));
        detail.add(cinValue);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(approveButton);
        buttons.add(rejectButton);
        detail.add(buttons);

        add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), detail), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelection();
            }
        });
        refreshButton.addActionListener(e -> refresh());
        approveButton.addActionListener(e -> approve());
        rejectButton.addActionListener(e -> reject());
        showSelection();
    }

    @Override
    public void refresh() {
        refreshButton.setEnabled(false);
        statusLabel.setText(Messages.get("common.loading"));
        Async.run(service::listPending, rows -> {
            model.setRows(rows);
            statusLabel.setText(rows.isEmpty() ? Messages.get("verif.empty") : Messages.format("verif.count", rows.size()));
            refreshButton.setEnabled(true);
            showSelection();
        }, error -> {
            statusLabel.setText(" ");
            refreshButton.setEnabled(true);
            Dialogs.error(this, error);
        });
    }

    private VerificationView selected() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : model.rowAt(table.convertRowIndexToModel(viewRow));
    }

    private void showSelection() {
        VerificationView v = selected();
        nameValue.setText(v == null ? "-" : v.fullName() + "  (" + v.phone() + ")");
        businessValue.setText(v == null ? "-" : v.businessName() + " - " + v.city());
        emailValue.setText(v == null ? "-" : v.email());
        cinValue.setText(v == null ? "-" : v.cin());
        approveButton.setEnabled(v != null);
        rejectButton.setEnabled(v != null);
    }

    private void approve() {
        VerificationView v = selected();
        if (v == null || !Dialogs.confirm(this, Messages.format("verif.confirm.approve", v.businessName()))) {
            return;
        }
        run(() -> service.approve(adminId, v.professionalId()));
    }

    private void reject() {
        VerificationView v = selected();
        if (v == null) {
            return;
        }
        String note = Dialogs.ask(this, Messages.get("verif.reject.prompt"));
        if (note == null) {
            return;
        }
        run(() -> service.reject(adminId, v.professionalId(), note));
    }

    private void run(Runnable action) {
        approveButton.setEnabled(false);
        rejectButton.setEnabled(false);
        Async.run(() -> {
            action.run();
            return Boolean.TRUE;
        }, ok -> refresh(), error -> {
            Dialogs.error(this, error);
            refresh();
        });
    }
}
