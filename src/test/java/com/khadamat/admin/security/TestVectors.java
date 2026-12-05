/*
 * Projet : KHADAMAT
 * Fichier : TestVectors.java
 * Description : Valeurs de test partagees (CIN chiffree par le CinCrypto du backend)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.security;

public final class TestVectors {

    public static final String CIN_KEY = "dev-only-cin-key-change-me-0123456789";
    /** Produit par com.khadamat.api.security.CinCrypto (backend) pour la CIN AB123456 avec CIN_KEY. */
    public static final String CIN_AB123456 = "usiTZITyMLfNmFS8RoNkwIZ3iwo8vPFOu1pF6SWFUdst/p8c";

    private TestVectors() {
    }
}
