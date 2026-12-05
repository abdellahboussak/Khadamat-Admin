/*
 * Projet : KHADAMAT
 * Fichier : NameMatcherTest.java
 * Description : Tests unitaires de la comparaison entre le nom du compte et le nom de la carte
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameMatcherTest {

    @Test
    void normalizeRemovesAccentsCaseAndPunctuation() {
        assertEquals("fatima zahra o neil", NameMatcher.normalize("  Fatima-Zahra  O'Neil "));
        assertEquals("elodie celik", NameMatcher.normalize("Élodie ÇELIK"));
        assertEquals("", NameMatcher.normalize(null));
        assertEquals("", NameMatcher.normalize("1234 !!"));
    }

    @Test
    void sameWordsInAnyOrderAndCaseScore100() {
        assertEquals(100, NameMatcher.similarity("Ahmed El Ouali", "EL OUALI Ahmed"));
        assertEquals(100, NameMatcher.similarity("Hassan Benali", "benali  hassan"));
        assertEquals(100, NameMatcher.similarity("José Núñez", "JOSE NUNEZ"));
    }

    @Test
    void splitOrJoinedWordsStillMatchStrongly() {
        assertTrue(NameMatcher.similarity("Hassan Benali", "Hassan Ben Ali") >= NameMatcher.STRONG);
        assertTrue(NameMatcher.similarity("Ahmed El Ouali", "ELOUALI AHMED") >= NameMatcher.STRONG);
    }

    @Test
    void smallTypoStaysStrongButIsNotPerfect() {
        int score = NameMatcher.similarity("Abdellah Boussak", "Abdelah Boussak");
        assertTrue(score >= NameMatcher.STRONG && score < 100, "score = " + score);
    }

    @Test
    void differentPeopleScoreLow() {
        assertTrue(NameMatcher.similarity("Hassan Benali", "Karim Alaoui") < NameMatcher.CHECK);
        assertTrue(NameMatcher.similarity("Hassan Benali", "Youssef Idrissi") < NameMatcher.CHECK);
    }

    @Test
    void missingWordIsPenalised() {
        int score = NameMatcher.similarity("Hassan Benali", "Hassan");
        assertTrue(score < NameMatcher.STRONG && score >= 40, "score = " + score);
    }

    @Test
    void emptyOrNullGiveZero() {
        assertEquals(0, NameMatcher.similarity("", "Hassan"));
        assertEquals(0, NameMatcher.similarity("Hassan", null));
        assertEquals(0, NameMatcher.similarity("123", "456"));
    }

    @Test
    void levenshteinDistance() {
        assertEquals(0, NameMatcher.distance("ali", "ali"));
        assertEquals(3, NameMatcher.distance("", "ali"));
        assertEquals(3, NameMatcher.distance("kitten", "sitting"));
    }
}
