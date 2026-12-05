/*
 * Projet : KHADAMAT
 * Fichier : UsersPanel.java
 * Description : Ecran des utilisateurs : recherche filtree, suspension, reactivation, deverrouillage
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.model.UserSummary;
import com.khadamat.admin.service.UserAdminService;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.ui.component.CsvExportButton;
import com.khadamat.admin.ui.component.Dialogs;
import com.khadamat.admin.ui.component.EntityTableModel;
import com.khadamat.admin.ui.component.EntityTableModel.Column;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.Formats;
import com.khadamat.admin.util.Labels;
import com.khadamat.admin.util.Messages;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.util.List;

public class UsersPanel extends JPanel implements Refreshable {

    private static final Object ALL = new Object();

    private final transient UserAdminService service;
    private final long adminId;
    private final EntityTableModel<UserSummary> model = new EntityTableModel<>(List.of(
            new Column<UserSummary>("ID", UserSummary::id),
            new Column<UserSummary>(Messages.get("users.col.role"), u -> Labels.role(u.role())),
            new Column<UserSummary>(Messages.get("users.col.name"), UserSummary::fullName),
            new Column<UserSummary>(Messages.get("users.col.email"), UserSummary::email),
            new Column<UserSummary>(Messages.get("users.col.phone"), UserSummary::phone),
            new Column<UserSummary>(Messages.get("users.col.status"), u -> Labels.status(u.status())),
            new Column<UserSummary>(Messages.get("users.col.failures"), UserSummary::failedLoginAttempts),
            new Column<UserSummary>(Messages.get("users.col.locked"), u -> Formats.dateTime(u.lockedUntil())),
            new Column<UserSummary>(Messages.get("users.col.created"), u -> Formats.dateTime(u.createdAt()))));
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<Object> roleCombo = new JComboBox<>();
    private final JComboBox<Object> statusCombo = new JComboBox<>();
    private final JButton searchButton = new JButton(Messages.get("users.search"));
    private final JButton suspendButton = new JButton(Messages.get("users.suspend"));
    private final JButton reactivateButton = new JButton(Messages.get("users.reactivate"));
    private final JButton unlockButton = new JButton(Messages.get("users.unlock"));
    private final JLabel statusLabel = new JLabel(" ");

    public UsersPanel(UserAdminService service, long adminId) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.adminId = adminId;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        roleCombo.addItem(ALL);
        for (Role role : Role.values()) {
            roleCombo.addItem(role);
        }
        statusCombo.addItem(ALL);
        for (UserStatus status : UserStatus.values()) {
            statusCombo.addItem(status);
        }
        DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                                   boolean selected, boolean focus) {
                String text = value == ALL ? Messages.get("common.all")
                        : value instanceof Role r ? Labels.role(r) : Labels.status((UserStatus) value);
                return super.getListCellRendererComponent(list, text, index, selected, focus);
            }
        };
        roleCombo.setRenderer(renderer);
        statusCombo.setRenderer(renderer);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel(Messages.get("users.filter.text")));
        filters.add(searchField);
        filters.add(new JLabel(Messages.get("users.col.role")));
        filters.add(roleCombo);
        filters.add(new JLabel(Messages.get("users.col.status")));
        filters.add(statusCombo);
        filters.add(searchButton);
        filters.add(statusLabel);
        add(filters, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(Theme.ROW_HEIGHT);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(suspendButton);
        actions.add(reactivateButton);
        actions.add(unlockButton);
        actions.add(CsvExportButton.create(table, "utilisateurs"));
        add(actions, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtons();
            }
        });
        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        suspendButton.addActionListener(e -> act("users.confirm.suspend", id -> service.suspend(adminId, id)));
        reactivateButton.addActionListener(e -> act("users.confirm.reactivate", id -> service.reactivate(adminId, id)));
        unlockButton.addActionListener(e -> act("users.confirm.unlock", id -> service.unlock(adminId, id)));
        updateButtons();
    }

    @Override
    public void refresh() {
        Role role = roleCombo.getSelectedItem() instanceof Role r ? r : null;
        UserStatus status = statusCombo.getSelectedItem() instanceof UserStatus s ? s : null;
        String text = searchField.getText();
        searchButton.setEnabled(false);
        statusLabel.setText(Messages.get("common.loading"));
        Async.run(() -> service.search(text, role, status), rows -> {
            model.setRows(rows);
            statusLabel.setText(Messages.format("users.count", rows.size()));
            searchButton.setEnabled(true);
            updateButtons();
        }, error -> {
            statusLabel.setText(" ");
            searchButton.setEnabled(true);
            Dialogs.error(this, error);
        });
    }

    private UserSummary selected() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : model.rowAt(table.convertRowIndexToModel(viewRow));
    }

    private void updateButtons() {
        UserSummary u = selected();
        boolean locked = u != null && (u.failedLoginAttempts() > 0
                || (u.lockedUntil() != null && u.lockedUntil().isAfter(LocalDateTime.now())));
        suspendButton.setEnabled(u != null && u.status() == UserStatus.ACTIVE && u.role() != Role.ADMIN
                && u.id() != adminId);
        reactivateButton.setEnabled(u != null && u.status() == UserStatus.SUSPENDED);
        unlockButton.setEnabled(locked);
    }

    private void act(String confirmKey, java.util.function.LongConsumer action) {
        UserSummary u = selected();
        if (u == null || !Dialogs.confirm(this, Messages.format(confirmKey, u.fullName()))) {
            return;
        }
        Async.run(() -> {
            action.accept(u.id());
            return Boolean.TRUE;
        }, ok -> refresh(), error -> {
            Dialogs.error(this, error);
            refresh();
        });
    }
}
