/*
 * Projet : KHADAMAT
 * Fichier : VerificationView.java
 * Description : Demande de verification prete a afficher (CIN dechiffree ou message de remplacement)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

public record VerificationView(long professionalId, String fullName, String businessName, String city,
                               String phone, String email, String cin) {
}
