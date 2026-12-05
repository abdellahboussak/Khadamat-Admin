/*
 * Projet : KHADAMAT
 * Fichier : ChartAxisTest.java
 * Description : Tests unitaires du calcul des graduations des graphiques
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChartAxisTest {

    @Test
    void petitesValeursGardentUnPasEntier() {
        assertEquals(1, AbstractChartPanel.axisStep(0));
        assertEquals(1, AbstractChartPanel.axisStep(1));
        assertEquals(1, AbstractChartPanel.axisStep(4));
        assertEquals(2, AbstractChartPanel.axisStep(5));
        assertEquals(3, AbstractChartPanel.axisStep(12));
    }

    @Test
    void grandesValeursSontArrondiesSurDesPasRonds() {
        assertEquals(15, AbstractChartPanel.axisStep(41));
        assertEquals(25, AbstractChartPanel.axisStep(100));
        assertEquals(300, AbstractChartPanel.axisStep(1200));
    }

    @Test
    void lAxeCouvreToujoursLaValeurMaximale() {
        for (int max = 0; max <= 5000; max++) {
            assertTrue(AbstractChartPanel.axisStep(max) * 4 >= max, "max=" + max);
        }
    }
}
