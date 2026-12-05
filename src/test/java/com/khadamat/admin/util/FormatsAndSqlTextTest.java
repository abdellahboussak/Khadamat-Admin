/*
 * Projet : KHADAMAT
 * Fichier : FormatsAndSqlTextTest.java
 * Description : Tests unitaires des formats d'affichage et de l'echappement LIKE
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatsAndSqlTextTest {

    @Test
    void dateAbsenteDonneChaineVide() {
        assertEquals("", Formats.dateTime(null));
    }

    @Test
    void dateFormateeJourMoisAnnee() {
        assertEquals("05/12/2026 09:07", Formats.dateTime(LocalDateTime.of(2026, 12, 5, 9, 7)));
    }

    @Test
    void likeEchappeLesCaracteresSpeciaux() {
        assertEquals("%karim%", SqlText.likeContains("karim"));
        assertEquals("%50\\%\\_\\\\%", SqlText.likeContains("50%_\\"));
    }
}
