/*
 * Projet : KHADAMAT
 * Fichier : SqlText.java
 * Description : Preparation du texte saisi pour un LIKE (echappement de % _ et \)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

public final class SqlText {

    private SqlText() {
    }

    /** "50%" devient "%50\%%" : les caracteres speciaux saisis sont cherches tels quels. */
    public static String likeContains(String text) {
        String escaped = text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
