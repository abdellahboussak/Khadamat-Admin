/*
 * Projet : KHADAMAT
 * Fichier : DashboardCounters.java
 * Description : Compteurs du tableau de bord
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.math.BigDecimal;

public record DashboardCounters(int activeUsers, int verifiedProfessionals, int pendingVerifications,
                                int openReports, int bookingsToday, BigDecimal revenueLast30Days) {
}
