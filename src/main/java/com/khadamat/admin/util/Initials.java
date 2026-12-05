/*
 * Projet : KHADAMAT
 * Fichier : Initials.java
 * Description : Initiales d'un nom pour l'avatar (ex. Karim Admin -> KA)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

public final class Initials {

    private Initials() {
    }

    /** Premiere lettre des deux premiers mots, en majuscules ; "?" si le nom est vide. */
    public static String of(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "?";
        }
        String[] words = fullName.trim().split("\\s+");
        String initials = words.length == 1 ? words[0].substring(0, 1)
                : words[0].substring(0, 1) + words[1].substring(0, 1);
        return initials.toUpperCase();
    }
}
