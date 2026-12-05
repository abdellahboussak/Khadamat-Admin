/*
 * Projet : KHADAMAT
 * Fichier : ProfessionalsPanel.java
 * Description : Ecran des professionnels : score de risque, niveau colore, filtre et suspension du compte
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.ProfessionalRisk;
import com.khadamat.admin.model.RiskLevel;
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.service.RiskScoreService;
import com.khadamat.admin.service.UserAdminService;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.ui.component.CsvExportButton;
import com.khadamat.admin.ui.component.Dialogs;
import com.khadamat.admin.ui.component.EntityTableModel;
import com.khadamat.admin.ui.component.EntityTableModel.Column;
import com.khadamat.admin.ui.component.FilterCombo;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.Labels;
import com.khadamat.admin.util.Messages;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;

public class ProfessionalsPanel extends JPanel implements Refreshable {

    private static final int LEVEL_COLUMN = 9;

    private final transient RiskScoreService risks;
    private final transient UserAdminService users;
    private final long adminId;
    private final EntityTableModel<ProfessionalRisk> model = new EntityTableModel<>(List.of(
            new Column<ProfessionalRisk>(Messages.get("pros.col.name"), r -> r.stats().fullName()),
            new Column<ProfessionalRisk>(Messages.get("pros.col.business"), r -> r.stats().businessName()),
            new Column<ProfessionalRisk>(Messages.get("pros.col.city"), r -> r.stats().city()),
            new Column<ProfessionalRisk>(Messages.get("pros.col.account"), r -> Labels.status(r.stats().accountStatus())),
            new Column<ProfessionalRisk>(Messages.get("pros.col.rating"),
                    r -> r.stats().ratingCount() == 0 ? "-" : String.format("%.1f (%d)", r.stats().ratingAvg(), r.stats().ratingCount())),
            new Column<ProfessionalRisk>(Messages.get("pros.col.done"), r -> r.stats().completedCount()),
            new Column<ProfessionalRisk>(Messages.get("pros.col.cancelled"),
                    r -> r.stats().cancelledByProfessional() + " / " + r.stats().totalBookings()),
            new Column<ProfessionalRisk>(Messages.get("pros.col.reports"), r -> r.stats().openReports()),
            new Column<ProfessionalRisk>(Messages.get("pros.col.score"), ProfessionalRisk::score),
            new Column<ProfessionalRisk>(Messages.get("pros.col.level"), ProfessionalRisk::level)));
    private final JTable table = new JTable(model);
    private final FilterCombo<RiskLevel> levelFilter = new FilterCombo<>(RiskLevel.class, Labels::risk);
    private final JButton refreshButton = new JButton(Messages.get("common.refresh"));
    private final JButton suspendButton = new JButton(Messages.get("pros.suspend"));
    private final JLabel statusLabel = new JLabel(" ");

    public ProfessionalsPanel(RiskScoreService risks, UserAdminService users, long adminId) {
        super(new BorderLayout(8, 8));
        this.risks = risks;
        this.users = users;
        this.adminId = adminId;
        setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel(Messages.get("pros.col.level")));
        top.add(levelFilter);
        top.add(refreshButton);
        top.add(suspendButton);
        top.add(CsvExportButton.create(table, "professionnels"));
        top.add(statusLabel);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(Theme.ROW_HEIGHT);
        table.getColumnModel().getColumn(LEVEL_COLUMN).setCellRenderer(new LevelRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel help = new JLabel(Messages.get("pros.help"));
        help.setFont(Theme.SMALL);
        help.setForeground(Theme.TEXT_MUTED);
        add(help, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtons();
            }
        });
        refreshButton.addActionListener(e -> refresh());
        levelFilter.addActionListener(e -> refresh());
        suspendButton.addActionListener(e -> suspend());
        updateButtons();
    }

    @Override
    public void refresh() {
        RiskLevel filter = levelFilter.selected();
        refreshButton.setEnabled(false);
        statusLabel.setText(Messages.get("common.loading"));
        Async.run(() -> risks.list(filter), rows -> {
            model.setRows(rows);
            statusLabel.setText(Messages.format("pros.count", rows.size()));
            refreshButton.setEnabled(true);
            updateButtons();
        }, error -> {
            statusLabel.setText(" ");
            refreshButton.setEnabled(true);
            Dialogs.error(this, error);
        });
    }

    private ProfessionalRisk selected() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : model.rowAt(table.convertRowIndexToModel(viewRow));
    }

    private void updateButtons() {
        ProfessionalRisk r = selected();
        suspendButton.setEnabled(r != null && r.stats().accountStatus() == UserStatus.ACTIVE);
    }

    private void suspend() {
        ProfessionalRisk r = selected();
        if (r == null || !Dialogs.confirm(this, Messages.format("pros.confirm.suspend", r.stats().fullName(), r.score()))) {
            return;
        }
        Async.run(() -> {
            users.suspend(adminId, r.stats().professionalId());
            return Boolean.TRUE;
        }, ok -> refresh(), error -> {
            Dialogs.error(this, error);
            refresh();
        });
    }

    /** Pastille de couleur : vert faible, orange moyen, rouge eleve. */
    private static final class LevelRenderer extends DefaultTableCellRenderer {

        LevelRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus,
                                                       int row, int column) {
            RiskLevel level = (RiskLevel) value;
            super.getTableCellRendererComponent(table, Labels.risk(level), selected, focus, row, column);
            Color color = switch (level) {
                case LOW -> Theme.SUCCESS;
                case MEDIUM -> Theme.WARNING;
                case HIGH -> Theme.ERROR;
            };
            setForeground(Color.WHITE);
            setBackground(color);
            setFont(Theme.font(java.awt.Font.BOLD, 13));
            return this;
        }
    }
}
