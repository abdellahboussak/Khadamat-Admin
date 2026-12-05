/*
 * Projet : KHADAMAT
 * Fichier : StatsService.java
 * Description : Donnees du tableau de bord : compteurs, reservations par jour (jours vides a zero), par statut et par categorie
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.StatsDao;
import com.khadamat.admin.model.BookingStatus;
import com.khadamat.admin.model.DashboardCounters;
import com.khadamat.admin.model.DashboardStats;
import com.khadamat.admin.model.DayCount;
import com.khadamat.admin.model.LabelCount;
import com.khadamat.admin.util.Labels;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatsService {

    static final int DAYS_SHOWN = 14;
    static final int REVENUE_DAYS = 30;
    static final int TOP_COUNT = 5;

    private final StatsDao dao;
    private final Clock clock;

    public StatsService(StatsDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock;
    }

    public DashboardStats dashboard() {
        LocalDate today = LocalDate.now(clock);
        LocalDate firstDay = today.minusDays(DAYS_SHOWN - 1L);
        DashboardCounters counters = dao.counters(today.atStartOfDay(), today.plusDays(1).atStartOfDay(),
                today.minusDays(REVENUE_DAYS - 1L).atStartOfDay());
        if (counters.revenueLast30Days() == null) {
            counters = new DashboardCounters(counters.activeUsers(), counters.verifiedProfessionals(),
                    counters.pendingVerifications(), counters.openReports(), counters.bookingsToday(), BigDecimal.ZERO);
        }
        return new DashboardStats(counters,
                fillDays(dao.bookingsPerDay(firstDay.atStartOfDay(), today.plusDays(1).atStartOfDay()), firstDay),
                fillStatuses(dao.bookingsByStatus()), dao.bookingsByCategory(), dao.topProfessionals(TOP_COUNT));
    }

    /** Une valeur par jour sur DAYS_SHOWN jours, meme sans reservation (sinon la courbe saute des jours). */
    static List<DayCount> fillDays(List<DayCount> found, LocalDate firstDay) {
        Map<LocalDate, Integer> byDay = new HashMap<>();
        found.forEach(d -> byDay.merge(d.day(), d.count(), Integer::sum));
        List<DayCount> result = new ArrayList<>();
        for (int i = 0; i < DAYS_SHOWN; i++) {
            LocalDate day = firstDay.plusDays(i);
            result.add(new DayCount(day, byDay.getOrDefault(day, 0)));
        }
        return result;
    }

    /** Les six statuts dans l'ordre du cycle de vie, avec leur libelle francais, meme a zero. */
    static List<LabelCount> fillStatuses(List<LabelCount> found) {
        Map<String, Integer> byStatus = new HashMap<>();
        found.forEach(c -> byStatus.merge(c.label(), c.count(), Integer::sum));
        List<LabelCount> result = new ArrayList<>();
        for (BookingStatus status : BookingStatus.values()) {
            result.add(new LabelCount(Labels.bookingStatus(status), byStatus.getOrDefault(status.name(), 0)));
        }
        return result;
    }
}
