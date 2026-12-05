/*
 * Projet : KHADAMAT
 * Fichier : ReportsPanel.java
 * Description : Ecran des signalements : liste filtree, detail avec reservation et chat, mise en examen et cloture
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.ReportDetail;
import com.khadamat.admin.model.ReportStatus;
import com.khadamat.admin.model.ReportView;
import com.khadamat.admin.service.ReportService;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.ui.component.Dialogs;
import com.khadamat.admin.ui.component.EntityTableModel;
import com.khadamat.admin.ui.component.EntityTableModel.Column;
import com.khadamat.admin.ui.component.FilterCombo;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.Formats;
import com.khadamat.admin.util.Labels;
import com.khadamat.admin.util.Messages;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class ReportsPanel extends JPanel implements Refreshable {

    private final transient ReportService service;
    private final long adminId;
    private final EntityTableModel<ReportView> model = new EntityTableModel<>(List.of(
            new Column<ReportView>("ID", ReportView::id),
            new Column<ReportView>(Messages.get("reports.col.kind"), r -> Labels.reportKind(r.kind())),
            new Column<ReportView>(Messages.get("reports.col.reason"), ReportView::reason),
            new Column<ReportView>(Messages.get("reports.col.status"), r -> Labels.reportStatus(r.status())),
            new Column<ReportView>(Messages.get("reports.col.reporter"), ReportView::reporterName),
            new Column<ReportView>(Messages.get("reports.col.reported"), ReportView::reportedName),
            new Column<ReportView>(Messages.get("reports.col.created"), r -> Formats.dateTime(r.createdAt()))));
    private final JTable table = new JTable(model);
    private final FilterCombo<ReportStatus> statusFilter = new FilterCombo<>(ReportStatus.class, Labels::reportStatus);
    private final JButton refreshButton = new JButton(Messages.get("common.refresh"));
    private final JLabel statusLabel = new JLabel(" ");
    private final JTextArea detailArea = new JTextArea();
    private final JTextField noteField = new JTextField(30);
    private final JButton reviewButton = new JButton(Messages.get("reports.in_review"));
    private final JButton closeButton = new JButton(Messages.get("reports.close"));
    private long shownReportId = -1;

    public ReportsPanel(ReportService service, long adminId) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.adminId = adminId;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel(Messages.get("reports.col.status")));
        top.add(statusFilter);
        top.add(refreshButton);
        top.add(statusLabel);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(Theme.ROW_HEIGHT);

        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel(Messages.get("reports.note")));
        actions.add(noteField);
        actions.add(reviewButton);
        actions.add(closeButton);
        JPanel detail = new JPanel(new BorderLayout(4, 4));
        detail.setBorder(BorderFactory.createTitledBorder(Messages.get("reports.detail")));
        detail.add(new JScrollPane(detailArea), BorderLayout.CENTER);
        detail.add(actions, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), detail);
        split.setResizeWeight(0.4);
        add(split, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelection();
            }
        });
        refreshButton.addActionListener(e -> refresh());
        statusFilter.addActionListener(e -> refresh());
        reviewButton.addActionListener(e -> review(ReportStatus.IN_REVIEW));
        closeButton.addActionListener(e -> {
            if (Dialogs.confirm(this, Messages.get("reports.confirm.close"))) {
                review(ReportStatus.CLOSED);
            }
        });
        setActionsEnabled(null);
    }

    @Override
    public void refresh() {
        ReportStatus filter = statusFilter.selected();
        refreshButton.setEnabled(false);
        statusLabel.setText(Messages.get("common.loading"));
        Async.run(() -> service.list(filter), rows -> {
            model.setRows(rows);
            statusLabel.setText(Messages.format("reports.count", rows.size()));
            refreshButton.setEnabled(true);
            showSelection();
        }, error -> {
            statusLabel.setText(" ");
            refreshButton.setEnabled(true);
            Dialogs.error(this, error);
        });
    }

    private ReportView selected() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : model.rowAt(table.convertRowIndexToModel(viewRow));
    }

    private void showSelection() {
        ReportView report = selected();
        setActionsEnabled(report);
        if (report == null) {
            shownReportId = -1;
            detailArea.setText(Messages.get("reports.select"));
            return;
        }
        shownReportId = report.id();
        detailArea.setText(Messages.get("common.loading"));
        noteField.setText(report.adminNote() == null ? "" : report.adminNote());
        long requested = report.id();
        Async.run(() -> service.details(requested), detail -> {
            if (requested == shownReportId) { // l'administrateur n'a pas change de ligne entre-temps
                detailArea.setText(describe(detail));
                detailArea.setCaretPosition(0);
            }
        }, error -> Dialogs.error(this, error));
    }

    private void setActionsEnabled(ReportView report) {
        boolean open = report != null && report.status() != ReportStatus.CLOSED;
        reviewButton.setEnabled(open);
        closeButton.setEnabled(open);
        noteField.setEnabled(open);
    }

    private void review(ReportStatus newStatus) {
        ReportView report = selected();
        if (report == null) {
            return;
        }
        String note = noteField.getText();
        Async.run(() -> {
            service.review(adminId, report.id(), newStatus, note);
            return Boolean.TRUE;
        }, ok -> refresh(), error -> {
            Dialogs.error(this, error);
            refresh();
        });
    }

    private static String describe(ReportDetail d) {
        ReportView r = d.report();
        StringBuilder sb = new StringBuilder();
        sb.append(Labels.reportKind(r.kind())).append(" #").append(r.id()).append(" - ").append(r.reason()).append('\n');
        sb.append(Messages.format("reports.d.people", r.reporterName(), r.reportedName())).append('\n');
        if (r.details() != null) {
            sb.append('\n').append(r.details()).append('\n');
        }
        if (r.adminNote() != null) {
            sb.append('\n').append(Messages.format("reports.d.note", r.adminNote())).append('\n');
        }
        if (d.booking() != null) {
            var b = d.booking();
            sb.append('\n').append(Messages.format("reports.d.booking", b.id(), b.serviceTitle(), b.clientName(),
                    b.professionalName(), Formats.dateTime(b.scheduledStart()), Labels.bookingStatus(b.status())))
                    .append('\n');
        }
        sb.append('\n').append(Messages.get("reports.d.chat")).append('\n');
        if (d.messages().isEmpty()) {
            sb.append(Messages.get("reports.d.nochat")).append('\n');
        }
        d.messages().forEach(m -> sb.append('[').append(Formats.dateTime(m.sentAt())).append("] ")
                .append(m.senderName()).append(" : ").append(m.body()).append('\n'));
        return sb.toString();
    }
}
