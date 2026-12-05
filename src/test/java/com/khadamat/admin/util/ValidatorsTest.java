/*
 * Projet : KHADAMAT
 * Fichier : ValidatorsTest.java
 * Description : Tests unitaires des controles de saisie
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import com.khadamat.admin.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorsTest {

    @Test
    void emailValide() {
        assertTrue(Validators.isEmail("admin@khadamat.ma"));
        assertTrue(Validators.isEmail("  admin@khadamat.ma  "));
    }

    @Test
    void emailInvalide() {
        assertFalse(Validators.isEmail(null));
        assertFalse(Validators.isEmail("admin"));
        assertFalse(Validators.isEmail("admin@khadamat"));
        assertFalse(Validators.isEmail("a b@khadamat.ma"));
    }

    @Test
    void requireNotBlankRetourneValeurNettoyee() {
        assertEquals("abc", Validators.requireNotBlank("Champ", "  abc "));
    }

    @Test
    void requireNotBlankRefuseVide() {
        ValidationException e = assertThrows(ValidationException.class, () -> Validators.requireNotBlank("Le nom", "  "));
        assertEquals("Le nom est obligatoire.", e.getMessage());
    }

    @Test
    void requireMaxLengthRefuseTropLong() {
        assertThrows(ValidationException.class, () -> Validators.requireMaxLength("Note", "x".repeat(11), 10));
        assertEquals("x".repeat(10), Validators.requireMaxLength("Note", "x".repeat(10), 10));
    }
}
