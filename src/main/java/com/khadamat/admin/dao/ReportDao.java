/*
 * Projet : KHADAMAT
 * Fichier : ReportDao.java
 * Description : Contrat d'acces aux signalements (table reports)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.ReportStatus;
import com.khadamat.admin.model.ReportView;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReportDao {

    /** @param status null = tous ; les plus recents d'abord (500 maximum) */
    List<ReportView> search(ReportStatus status);

    Optional<ReportView> findById(long reportId);

    /** @param closedAt date de cloture, null tant que le signalement n'est pas clos */
    int review(long reportId, ReportStatus status, String adminNote, LocalDateTime closedAt);
}
