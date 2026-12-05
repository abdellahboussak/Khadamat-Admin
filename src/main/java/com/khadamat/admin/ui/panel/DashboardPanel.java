/*
 * Projet : KHADAMAT
 * Fichier : DashboardPanel.java
 * Description : Tableau de bord : compteurs, courbe et barres des reservations, classement ; actualisation automatique
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.DashboardCounters;
import com.khadamat.admin.model.DashboardStats;
import com.khadamat.admin.model.TopProfessional;
import com.khadamat.admin.service.StatsService;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.ui.component.BarChartPanel;
import com.khadamat.admin.ui.component.EntityTableModel;
import com.khadamat.admin.ui.component.EntityTableModel.Column;
import com.khadamat.admin.ui.component.LineChartPanel;
import com.khadamat.admin.ui.component.StatCard;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.ErrorMessages;
import com.khadamat.admin.util.Formats;
import com.khadamat.admin.util.Messages;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.HierarchyEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel implements Refreshable {

    static final int AUTO_REFRESH_MS = 15_000;

    private final transient StatsService service;
    private final StatCard usersCard = new StatCard(Messages.get("dash.users"), Theme.CHART_COLORS[0]);
    private final StatCard prosCard = new StatCard(Messages.get("dash.pros"), Theme.CHART_COLORS[1]);
    private final StatCard todayCard = new StatCard(Messages.get("dash.today"), Theme.CHART_COLORS[3]);
    private final StatCard revenueCard = new StatCard(Messages.get("dash.revenue"), Theme.CHART_COLORS[2]);
    private final StatCard pendingCard = new StatCard(Messages.get("dash.pending"), Theme.CHART_COLORS[5]);
    private final StatCard reportsCard = new StatCard(Messages.get("dash.reports"), Theme.CHART_COLORS[4]);
    private final LineChartPanel dayChart = new LineChartPanel(Messages.get("dash.chart.days"));
    private final BarChartPanel statusChart = new BarChartPanel(Messages.get("dash.chart.status"));
    private final BarChartPanel categoryChart = new BarChartPanel(Messages.get("dash.chart.category"));
    private final EntityTableModel<TopProfessional> topModel = new EntityTableModel<>(List.of(
            new Column<TopProfessional>(Messages.get("dash.top.name"), TopProfessional::businessName),
            new Column<TopProfessional>(Messages.get("dash.top.rating"), t -> String.format("%.2f / 5", t.ratingAvg())),
            new Column<TopProfessional>(Messages.get("dash.top.done"), TopProfessional::completedCount)));
    private final JLabel updatedLabel = new JLabel(" ");
    private final Timer timer = new Timer(AUTO_REFRESH_MS, e -> refresh());
    private boolean loading;

    public DashboardPanel(StatsService service) {
        super(new BorderLayout(0, 10));
        this.service = service;
        setBackground(Theme.PAGE_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));

        updatedLabel.setFont(Theme.SMALL);
        updatedLabel.setForeground(Theme.TEXT_MUTED);
        add(updatedLabel, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        JPanel cards = new JPanel(new GridLayout(2, 3, 14, 14));
        cards.setOpaque(false);
        for (StatCard card : List.of(usersCard, prosCard, todayCard, revenueCard, pendingCard, reportsCard)) {
            card.setPreferredSize(new Dimension(220, 78));
            cards.add(card);
        }
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 14, 0);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        content.add(cards, c);

        c.gridwidth = 1;
        c.gridy = 1;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 14, 14);
        c.weightx = 1.6;
        content.add(dayChart, c);
        c.gridx = 1;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 14, 0);
        content.add(statusChart, c);

        c.gridx = 0;
        c.gridy = 2;
        c.weightx = 1.6;
        c.insets = new Insets(0, 0, 0, 14);
        content.add(categoryChart, c);
        c.gridx = 1;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        content.add(topPanel(), c);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        // actualisation automatique uniquement quand l'ecran est visible
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    timer.start();
                } else {
                    timer.stop();
                }
            }
        });
    }

    private JPanel topPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Theme.CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        JLabel title = new JLabel(Messages.get("dash.top.title"));
        title.setFont(Theme.font(java.awt.Font.BOLD, 15));
        panel.add(title, BorderLayout.NORTH);
        JTable table = new JTable(topModel);
        table.setFillsViewportHeight(true);
        table.setBackground(Theme.CARD_BACKGROUND);
        table.setRowHeight(Theme.ROW_HEIGHT);
        table.setShowGrid(false);
        table.setEnabled(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.CARD_BACKGROUND);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void refresh() {
        if (loading) {
            return; // la requete precedente n'est pas terminee : on n'empile pas les appels
        }
        loading = true;
        Async.run(service::dashboard, stats -> {
            loading = false;
            show(stats);
            updatedLabel.setForeground(Theme.TEXT_MUTED);
            updatedLabel.setText(Messages.format("dash.updated", DateTimeFormatter.ofPattern("HH:mm:ss").format(LocalTime.now())));
        }, error -> {
            loading = false;
            updatedLabel.setForeground(Theme.ERROR);
            updatedLabel.setText(ErrorMessages.of(error));
        });
    }

    /** Affiche des statistiques deja calculees (appele sur le thread Swing). */
    public void show(DashboardStats stats) {
        DashboardCounters c = stats.counters();
        usersCard.setValue(String.valueOf(c.activeUsers()));
        prosCard.setValue(String.valueOf(c.verifiedProfessionals()));
        todayCard.setValue(String.valueOf(c.bookingsToday()));
        revenueCard.setValue(Formats.money(c.revenueLast30Days()));
        pendingCard.setValue(String.valueOf(c.pendingVerifications()));
        reportsCard.setValue(String.valueOf(c.openReports()));
        dayChart.setData(stats.bookingsPerDay());
        statusChart.setData(stats.bookingsByStatus());
        categoryChart.setData(stats.bookingsByCategory());
        topModel.setRows(stats.topProfessionals());
    }
}
