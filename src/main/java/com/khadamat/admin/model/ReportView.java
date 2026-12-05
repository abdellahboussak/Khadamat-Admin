/*
 * Projet : KHADAMAT
 * Fichier : ReportView.java
 * Description : Signalement ou reclamation avec les noms des personnes concernees
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.time.LocalDateTime;

public record ReportView(long id, ReportKind kind, String reason, String details, ReportStatus status,
                         String adminNote, Long bookingId, String reporterName, String reportedName,
                         LocalDateTime createdAt, LocalDateTime closedAt) {
}
