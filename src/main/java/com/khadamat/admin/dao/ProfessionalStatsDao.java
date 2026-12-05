/*
 * Projet : KHADAMAT
 * Fichier : ProfessionalStatsDao.java
 * Description : Contrat de lecture des indicateurs des professionnels (score de risque)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.ProfessionalStats;

import java.util.List;

public interface ProfessionalStatsDao {

    List<ProfessionalStats> findAll();
}
