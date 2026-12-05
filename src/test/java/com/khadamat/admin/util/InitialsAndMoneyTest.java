/*
 * Projet : KHADAMAT
 * Fichier : InitialsAndMoneyTest.java
 * Description : Tests unitaires des initiales d'avatar et du format monetaire
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InitialsAndMoneyTest {

    @Test
    void initialesDeDeuxMots() {
        assertEquals("KA", Initials.of("Karim Admin"));
        assertEquals("EO", Initials.of("  el Ouali   Ahmed "));
    }

    @Test
    void initialesCasLimites() {
        assertEquals("K", Initials.of("karim"));
        assertEquals("?", Initials.of(""));
        assertEquals("?", Initials.of(null));
        assertEquals("?", Initials.of("   "));
    }

    @Test
    void argentAvecDeuxDecimalesEtDevise() {
        String text = Formats.money(new BigDecimal("12450"));
        assertTrue(text.endsWith("450,00 MAD"), text);
        assertTrue(text.startsWith("12"), text);
        assertEquals("0,00 MAD", Formats.money(null));
    }
}
