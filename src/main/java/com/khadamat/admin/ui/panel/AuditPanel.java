/*
 * Projet : KHADAMAT
 * Fichier : AuditPanel.java
 * Description : Ecran du journal d'audit : dernieres actions des administrateurs, filtre par action, export CSV
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.AuditView;
import com.khadamat.admin.service.AuditLogService;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.ui.component.CsvExportButton;
import com.khadamat.admin.ui.component.Dialogs;
import com.khadamat.admin.ui.component.EntityTableModel;
import com.khadamat.admin.ui.component.EntityTableModel.Column;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.Formats;
import com.khadamat.admin.util.Messages;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class AuditPanel extends JPanel implements Refreshable {

    private static final Object ALL = new Object();
    private static final int LIMIT = 500;

    private final transient AuditLogService service;
    private final EntityTableModel<AuditView> model = new EntityTableModel<>(List.of(
            new Column<AuditView>(Messages.get("audit.col.date"), a -> Formats.dateTime(a.createdAt())),
            new Column<AuditView>(Messages.get("audit.col.admin"), AuditView::adminName),
            new Column<AuditView>(Messages.get("audit.col.action"), AuditView::action),
            new Column<AuditView>(Messages.get("audit.col.target"), a -> a.targetId() == null
                    ? a.targetType() : a.targetType() + " #" + a.targetId()),
            new Column<AuditView>(Messages.get("audit.col.details"), AuditView::details)));
    private final JTable table = new JTable(model);
    private final JComboBox<Object> actionCombo = new JComboBox<>();
    private final JButton refreshButton = new JButton(Messages.get("common.refresh"));
    private final JLabel statusLabel = new JLabel(" ");
    private boolean loadingActions;

    public AuditPanel(AuditLogService service) {
        super(new BorderLayout(8, 8));
        this.service = service;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        actionCombo.addItem(ALL);
        actionCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                                   boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list,
                        value == ALL ? Messages.get("common.all") : value, index, selected, focus);
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel(Messages.get("audit.col.action")));
        top.add(actionCombo);
        top.add(refreshButton);
        top.add(CsvExportButton.create(table, "journal_audit"));
        top.add(statusLabel);
        add(top, BorderLayout.NORTH);

        table.setAutoCreateRowSorter(true);
        table.setRowHeight(Theme.ROW_HEIGHT);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(java.awt.Color.WHITE);
        table.setFillsViewportHeight(true);
        add(scroll, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> refresh());
        actionCombo.addActionListener(e -> {
            if (!loadingActions) {
                refresh();
            }
        });
    }

    @Override
    public void refresh() {
        String action = actionCombo.getSelectedItem() instanceof String s ? s : null;
        refreshButton.setEnabled(false);
        statusLabel.setText(Messages.get("common.loading"));
        Async.run(() -> new Loaded(service.actions(), service.recent(action, LIMIT)), loaded -> {
            reloadActions(loaded.actions(), action);
            model.setRows(loaded.rows());
            statusLabel.setText(Messages.format("audit.count", loaded.rows().size(), LIMIT));
            refreshButton.setEnabled(true);
        }, error -> {
            statusLabel.setText(" ");
            refreshButton.setEnabled(true);
            Dialogs.error(this, error);
        });
    }

    /** Remplit la liste des actions sans declencher un nouveau chargement. */
    private void reloadActions(List<String> actions, String selected) {
        loadingActions = true;
        try {
            actionCombo.removeAllItems();
            actionCombo.addItem(ALL);
            actions.forEach(actionCombo::addItem);
            actionCombo.setSelectedItem(selected != null && actions.contains(selected) ? selected : ALL);
        } finally {
            loadingActions = false;
        }
    }

    private record Loaded(List<String> actions, List<AuditView> rows) {
    }
}
