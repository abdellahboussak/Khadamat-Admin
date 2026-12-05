/*
 * Projet : KHADAMAT
 * Fichier : Validators.java
 * Description : Controles de saisie reutilisables (champs obligatoires, e-mail, longueur)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import com.khadamat.admin.exception.ValidationException;

import java.util.regex.Pattern;

public final class Validators {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Validators() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static boolean isEmail(String value) {
        return value != null && EMAIL.matcher(value.trim()).matches();
    }

    /** @return la valeur sans espaces autour */
    public static String requireNotBlank(String fieldLabel, String value) {
        if (isBlank(value)) {
            throw new ValidationException(fieldLabel + " est obligatoire.");
        }
        return value.trim();
    }

    public static String requireMaxLength(String fieldLabel, String value, int max) {
        String clean = requireNotBlank(fieldLabel, value);
        if (clean.length() > max) {
            throw new ValidationException(fieldLabel + " ne doit pas dépasser " + max + " caractères.");
        }
        return clean;
    }
}
