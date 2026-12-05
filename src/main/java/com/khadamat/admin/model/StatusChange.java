/*
 * Projet : KHADAMAT
 * Fichier : StatusChange.java
 * Description : Ligne de l'historique des statuts d'une reservation
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.time.LocalDateTime;

public record StatusChange(String fromStatus, String toStatus, String changedBy, String note,
                           LocalDateTime changedAt) {
}
