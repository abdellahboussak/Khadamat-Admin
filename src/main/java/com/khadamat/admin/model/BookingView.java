/*
 * Projet : KHADAMAT
 * Fichier : BookingView.java
 * Description : Reservation prete a afficher (noms du client, du professionnel et du service)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingView(long id, String clientName, String professionalName, String serviceTitle,
                          LocalDateTime scheduledStart, LocalDateTime scheduledEnd, BookingStatus status,
                          BigDecimal estimatedPrice, BigDecimal finalPrice, String cancelReason,
                          String cancelledBy, LocalDateTime createdAt) {
}
