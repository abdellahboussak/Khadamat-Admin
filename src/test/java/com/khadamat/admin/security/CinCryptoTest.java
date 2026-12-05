/*
 * Projet : KHADAMAT
 * Fichier : CinCryptoTest.java
 * Description : Tests du dechiffrement CIN avec une valeur produite par le CinCrypto du backend
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CinCryptoTest {

    static final String KEY = TestVectors.CIN_KEY;
    static final String BACKEND_VALUE = TestVectors.CIN_AB123456;

    @Test
    void dechiffreUneValeurDuBackend() {
        assertEquals("AB123456", new CinCrypto(KEY).decrypt(BACKEND_VALUE));
    }

    @Test
    void mauvaiseCleEchoue() {
        CinCrypto wrong = new CinCrypto("another-secret-key-0123456789");
        assertThrows(IllegalStateException.class, () -> wrong.decrypt(BACKEND_VALUE));
    }

    @Test
    void valeurCorrompueEchoue() {
        assertThrows(IllegalStateException.class, () -> new CinCrypto(KEY).decrypt("pas-du-base64!!"));
    }

    @Test
    void cleTropCourteRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new CinCrypto("courte"));
    }
}
