/*
 * Projet : KHADAMAT
 * Fichier : AuditEntry.java
 * Description : Ligne du journal d'audit des actions de l'administrateur
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.time.LocalDateTime;

public record AuditEntry(long id, long adminId, String action, String targetType, Long targetId, String details,
                         LocalDateTime createdAt) {
}
