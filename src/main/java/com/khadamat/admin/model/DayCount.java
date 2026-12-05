/*
 * Projet : KHADAMAT
 * Fichier : DayCount.java
 * Description : Nombre de reservations pour un jour donne
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.time.LocalDate;

public record DayCount(LocalDate day, int count) {
}
