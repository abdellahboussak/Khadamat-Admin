/*
 * Projet : KHADAMAT
 * Fichier : Formats.java
 * Description : Formats d'affichage des dates
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import com.khadamat.admin.exception.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class Formats {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final DateTimeFormatter DATE_INPUT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Formats() {
    }

    /** @return chaine vide si la date est absente */
    public static String dateTime(LocalDateTime value) {
        return value == null ? "" : DATE_TIME.format(value);
    }

    /** @return null si le champ est vide ; @throws ValidationException si le format jj/mm/aaaa n'est pas respecte */
    public static LocalDate parseDate(String fieldLabel, String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE_INPUT);
        } catch (DateTimeParseException e) {
            throw new ValidationException(fieldLabel + " est invalide (format attendu : jj/mm/aaaa).");
        }
    }

    /** 12450 devient "12 450,00 MAD" (separateurs francais). */
    public static String money(BigDecimal amount) {
        return String.format(Locale.FRANCE, "%,.2f MAD", amount == null ? BigDecimal.ZERO : amount);
    }
}
