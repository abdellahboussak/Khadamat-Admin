/*
 * Projet : KHADAMAT
 * Fichier : StatsServiceTest.java
 * Description : Tests unitaires du tableau de bord : jours vides a zero, statuts complets, valeurs vides
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.StatsDao;
import com.khadamat.admin.model.DashboardCounters;
import com.khadamat.admin.model.DashboardStats;
import com.khadamat.admin.model.DayCount;
import com.khadamat.admin.model.LabelCount;
import com.khadamat.admin.model.TopProfessional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatsServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);

    private final List<LocalDateTime> counterArgs = new ArrayList<>();
    private List<DayCount> days = List.of();
    private List<LabelCount> statuses = List.of();
    private BigDecimal revenue = BigDecimal.ZERO;

    private final StatsDao dao = new StatsDao() {
        @Override
        public DashboardCounters counters(LocalDateTime todayStart, LocalDateTime tomorrowStart, LocalDateTime from) {
            counterArgs.addAll(List.of(todayStart, tomorrowStart, from));
            return new DashboardCounters(7, 5, 1, 2, 3, revenue);
        }

        @Override
        public List<DayCount> bookingsPerDay(LocalDateTime from, LocalDateTime toExclusive) {
            return days;
        }

        @Override
        public List<LabelCount> bookingsByStatus() {
            return statuses;
        }

        @Override
        public List<LabelCount> bookingsByCategory() {
            return List.of(new LabelCount("Plomberie", 4));
        }

        @Override
        public List<TopProfessional> topProfessionals(int limit) {
            return List.of(new TopProfessional("Plomberie R", 4.5, 12));
        }
    };

    @Test
    void baseVideDonneZerosEtGraphiquesComplets() {
        DashboardStats stats = new StatsService(dao, CLOCK).dashboard();
        assertEquals(14, stats.bookingsPerDay().size());
        assertTrue(stats.bookingsPerDay().stream().allMatch(d -> d.count() == 0));
        assertEquals(6, stats.bookingsByStatus().size());
        assertTrue(stats.bookingsByStatus().stream().allMatch(c -> c.count() == 0));
    }

    @Test
    void joursOrdonnesDuPlusAncienAuJourMemeEtJoursVidesRemplis() {
        days = List.of(new DayCount(LocalDate.of(2026, 12, 5), 3), new DayCount(LocalDate.of(2026, 11, 25), 2));
        List<DayCount> result = new StatsService(dao, CLOCK).dashboard().bookingsPerDay();
        assertEquals(LocalDate.of(2026, 11, 22), result.get(0).day());
        assertEquals(LocalDate.of(2026, 12, 5), result.get(13).day());
        assertEquals(3, result.get(13).count());
        assertEquals(2, result.get(3).count());
        assertEquals(0, result.get(4).count());
    }

    @Test
    void statutsDansLOrdreDuCycleDeVieAvecLibellesFrancais() {
        statuses = List.of(new LabelCount("COMPLETED", 9), new LabelCount("PENDING", 2));
        List<LabelCount> result = new StatsService(dao, CLOCK).dashboard().bookingsByStatus();
        assertEquals("En attente", result.get(0).label());
        assertEquals(2, result.get(0).count());
        assertEquals("Terminée", result.get(5).label());
        assertEquals(9, result.get(5).count());
    }

    @Test
    void fenetresDeDatesBienCalculees() {
        new StatsService(dao, CLOCK).dashboard();
        assertEquals(LocalDateTime.of(2026, 12, 5, 0, 0), counterArgs.get(0));
        assertEquals(LocalDateTime.of(2026, 12, 6, 0, 0), counterArgs.get(1));
        assertEquals(LocalDateTime.of(2026, 11, 6, 0, 0), counterArgs.get(2));
    }

    @Test
    void chiffreDAffairesAbsentDevientZero() {
        revenue = null;
        assertEquals(BigDecimal.ZERO, new StatsService(dao, CLOCK).dashboard().counters().revenueLast30Days());
    }
}
