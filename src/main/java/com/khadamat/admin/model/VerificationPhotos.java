/*
 * Projet : KHADAMAT
 * Fichier : VerificationPhotos.java
 * Description : Photos dechiffrees d'une demande, nom de la carte et score de ressemblance avec le nom du compte
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

/** Les images sont null tant que state n'est pas READY. nameScore : 0 a 100. */
public record VerificationPhotos(String cardName, byte[] cardImage, byte[] selfieImage, int nameScore,
                                 PhotoState state) {
}
