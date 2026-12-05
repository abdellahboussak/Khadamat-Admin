/*
 * Projet : KHADAMAT
 * Fichier : AppConfigTest.java
 * Description : Tests unitaires de la lecture de la configuration
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.config;

import com.khadamat.admin.exception.ConfigException;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppConfigTest {

    @Test
    void valeursParDefaut() {
        Properties p = new Properties();
        p.setProperty("db.user", "root");
        AppConfig config = AppConfig.fromProperties(p);
        assertEquals(AppConfig.DEFAULT_URL, config.url());
        assertEquals("", config.password());
        assertFalse(config.hasCinKey());
    }

    @Test
    void cleCinCourteIgnoree() {
        Properties p = new Properties();
        p.setProperty("db.user", "root");
        p.setProperty("security.cin-key", "trop-court");
        assertFalse(AppConfig.fromProperties(p).hasCinKey());
        p.setProperty("security.cin-key", "dev-only-cin-key-change-me-0123456789");
        assertTrue(AppConfig.fromProperties(p).hasCinKey());
    }

    @Test
    void utilisateurObligatoire() {
        assertThrows(ConfigException.class, () -> AppConfig.fromProperties(new Properties()));
    }
}
