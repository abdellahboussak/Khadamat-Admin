/*
 * Projet : KHADAMAT
 * Fichier : AuditQueryDao.java
 * Description : Contrat de lecture du journal d'audit (consultation par l'administrateur)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.AuditView;

import java.util.List;

public interface AuditQueryDao {

    /** @param action code d'action exact, ou null pour toutes les actions ; resultats du plus recent au plus ancien */
    List<AuditView> find(String action, int limit);

    /** @return les codes d'action deja presents dans le journal, tries */
    List<String> actions();
}
