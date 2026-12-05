/*
 * Projet : KHADAMAT
 * Fichier : BookingsPanel.java
 * Description : Ecran des reservations (lecture seule) : filtres par statut, dates et texte, historique des statuts
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.BookingStatus;
import com.khadamat.admin.model.BookingView;
import com.khadamat.admin.model.StatusChange;
import com.khadamat.admin.service.BookingService;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.ui.component.CsvExportButton;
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
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class BookingsPanel extends JPanel implements Refreshable {

    private final transient BookingService service;
    private final EntityTableModel<BookingView> model = new EntityTableModel<>(List.of(
            new Column<BookingView>("ID", BookingView::id),
            new Column<BookingView>(Messages.get("bookings.col.client"), BookingView::clientName),
            new Column<BookingView>(Messages.get("bookings.col.pro"), BookingView::professionalName),
            new Column<BookingView>(Messages.get("bookings.col.service"), BookingView::serviceTitle),
            new Column<BookingView>(Messages.get("bookings.col.date"), b -> Formats.dateTime(b.scheduledStart())),
            new Column<BookingView>(Messages.get("bookings.col.status"), b -> Labels.bookingStatus(b.status())),
            new Column<BookingView>(Messages.get("bookings.col.estimated"), BookingView::estimatedPrice),
            new Column<BookingView>(Messages.get("bookings.col.final"),
                    b -> b.finalPrice() == null ? "" : b.finalPrice())));
    private final EntityTableModel<StatusChange> historyModel = new EntityTableModel<>(List.of(
            new Column<StatusChange>(Messages.get("bookings.h.date"), c -> Formats.dateTime(c.changedAt())),
            new Column<StatusChange>(Messages.get("bookings.h.from"), c -> c.fromStatus() == null ? "" : c.fromStatus()),
            new Column<StatusChange>(Messages.get("bookings.h.to"), StatusChange::toStatus),
            new Column<StatusChange>(Messages.get("bookings.h.by"), c -> c.changedBy() == null ? "" : c.changedBy()),
            new Column<StatusChange>(Messages.get("bookings.h.note"), c -> c.note() == null ? "" : c.note())));
    private final JTable table = new JTable(model);
    private final FilterCombo<BookingStatus> statusFilter = new FilterCombo<>(BookingStatus.class, Labels::bookingStatus);
    private final JTextField fromField = new JTextField(8);
    private final JTextField toField = new JTextField(8);
    private final JTextField textField = new JTextField(14);
    private final JButton searchButton = new JButton(Messages.get("users.search"));
    private final JLabel statusLabel = new JLabel(" ");
    private long shownBookingId = -1;

    public BookingsPanel(BookingService service) {
        super(new BorderLayout(8, 8));
        this.service = service;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel(Messages.get("bookings.col.status")));
        filters.add(statusFilter);
        filters.add(new JLabel(Messages.get("bookings.from")));
        filters.add(fromField);
        filters.add(new JLabel(Messages.get("bookings.to")));
        filters.add(toField);
        filters.add(new JLabel(Messages.get("users.filter.text")));
        filters.add(textField);
        filters.add(searchButton);
        filters.add(CsvExportButton.create(table, "reservations"));
        filters.add(statusLabel);
        add(filters, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(Theme.ROW_HEIGHT);
        JTable historyTable = new JTable(historyModel);
        historyTable.setRowHeight(Theme.ROW_HEIGHT);
        JPanel history = new JPanel(new BorderLayout());
        history.setBorder(BorderFactory.createTitledBorder(Messages.get("bookings.history")));
        history.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), history);
        split.setResizeWeight(0.65);
        add(split, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showHistory();
            }
        });
        searchButton.addActionListener(e -> refresh());
        textField.addActionListener(e -> refresh());
        statusFilter.addActionListener(e -> refresh());
    }

    @Override
    public void refresh() {
        BookingStatus status = statusFilter.selected();
        String from = fromField.getText();
        String to = toField.getText();
        String text = textField.getText();
        searchButton.setEnabled(false);
        statusLabel.setText(Messages.get("common.loading"));
        Async.run(() -> service.search(status, from, to, text), rows -> {
            model.setRows(rows);
            statusLabel.setText(Messages.format("bookings.count", rows.size()));
            searchButton.setEnabled(true);
            showHistory();
        }, error -> {
            statusLabel.setText(" ");
            searchButton.setEnabled(true);
            Dialogs.error(this, error);
        });
    }

    private void showHistory() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            shownBookingId = -1;
            historyModel.setRows(List.of());
            return;
        }
        long id = model.rowAt(table.convertRowIndexToModel(viewRow)).id();
        shownBookingId = id;
        Async.run(() -> service.history(id), rows -> {
            if (id == shownBookingId) {
                historyModel.setRows(rows);
            }
        }, error -> Dialogs.error(this, error));
    }
}
