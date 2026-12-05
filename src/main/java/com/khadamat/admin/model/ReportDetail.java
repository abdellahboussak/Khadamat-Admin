/*
 * Projet : KHADAMAT
 * Fichier : ReportDetail.java
 * Description : Signalement avec sa reservation et la conversation associee
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.util.List;

/** booking vaut null quand le signalement n'est lie a aucune reservation. */
public record ReportDetail(ReportView report, BookingView booking, List<ChatMessage> messages) {
}
