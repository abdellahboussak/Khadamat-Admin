/*
 * Projet : KHADAMAT
 * Fichier : ProfessionalRisk.java
 * Description : Professionnel avec son score de risque (0 a 100) et son niveau
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

public record ProfessionalRisk(ProfessionalStats stats, int score, RiskLevel level) {
}
