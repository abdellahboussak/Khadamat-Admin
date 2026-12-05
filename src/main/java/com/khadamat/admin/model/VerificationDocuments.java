/*
 * Projet : KHADAMAT
 * Fichier : VerificationDocuments.java
 * Description : Photos chiffrees de verification telles qu'enregistrees par le backend (table verification_documents)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

public record VerificationDocuments(String cardName, byte[] cardImageEncrypted, byte[] selfieImageEncrypted) {
}
