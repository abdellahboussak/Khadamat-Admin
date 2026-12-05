/*
 * Projet : KHADAMAT
 * Fichier : ProfessionalStats.java
 * Description : Indicateurs bruts d'un professionnel utilises pour calculer son score de risque
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

public record ProfessionalStats(long professionalId, String fullName, String businessName, String city,
                                VerificationStatus verificationStatus, UserStatus accountStatus,
                                double ratingAvg, int ratingCount, int completedCount, int totalBookings,
                                int cancelledByProfessional, int openReports, int failedLoginAttempts) {
}
