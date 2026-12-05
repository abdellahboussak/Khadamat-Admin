/*
 * Projet : KHADAMAT
 * Fichier : BookingStatus.java
 * Description : Statuts d'une reservation (enum MySQL bookings.status)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

public enum BookingStatus {
    PENDING, ACCEPTED, REJECTED, CANCELLED, IN_PROGRESS, COMPLETED
}
