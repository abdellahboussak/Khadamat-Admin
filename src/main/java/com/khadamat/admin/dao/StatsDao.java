/*
 * Projet : KHADAMAT
 * Fichier : StatsDao.java
 * Description : Contrat de lecture des statistiques du tableau de bord (requetes d'agregation)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.DashboardCounters;
import com.khadamat.admin.model.DayCount;
import com.khadamat.admin.model.LabelCount;
import com.khadamat.admin.model.TopProfessional;

import java.time.LocalDateTime;
import java.util.List;

public interface StatsDao {

    /** @param todayStart/tomorrowStart bornes du jour ; revenueFrom debut de la fenetre du chiffre d'affaires */
    DashboardCounters counters(LocalDateTime todayStart, LocalDateTime tomorrowStart, LocalDateTime revenueFrom);

    /** Jours ayant au moins une reservation entre from (inclus) et toExclusive ; les jours vides sont absents. */
    List<DayCount> bookingsPerDay(LocalDateTime from, LocalDateTime toExclusive);

    /** label = nom brut du statut (ex. COMPLETED) */
    List<LabelCount> bookingsByStatus();

    /** label = nom francais de la categorie, du plus au moins demande */
    List<LabelCount> bookingsByCategory();

    List<TopProfessional> topProfessionals(int limit);
}
