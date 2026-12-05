/*
 * Projet : KHADAMAT
 * Fichier : DashboardStats.java
 * Description : Toutes les donnees affichees par le tableau de bord
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.util.List;

public record DashboardStats(DashboardCounters counters, List<DayCount> bookingsPerDay,
                             List<LabelCount> bookingsByStatus, List<LabelCount> bookingsByCategory,
                             List<TopProfessional> topProfessionals) {
}
