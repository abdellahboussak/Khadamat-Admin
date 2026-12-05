/*
 * Projet : KHADAMAT
 * Fichier : PendingVerification.java
 * Description : Demande de verification en attente telle que lue en base (CIN encore chiffree)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

public record PendingVerification(long professionalId, String firstName, String lastName, String businessName,
                                  String city, String phone, String email, String cinEncrypted) {
}
