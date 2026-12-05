/*
 * Projet : KHADAMAT
 * Fichier : AuditView.java
 * Description : Ligne du journal d'audit avec le nom de l'administrateur (affichage)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.time.LocalDateTime;

public record AuditView(long id, String adminName, String action, String targetType, Long targetId, String details,
                        LocalDateTime createdAt) {
}
