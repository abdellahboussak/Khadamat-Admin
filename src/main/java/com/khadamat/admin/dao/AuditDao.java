/*
 * Projet : KHADAMAT
 * Fichier : AuditDao.java
 * Description : Contrat d'acces au journal d'audit (table admin_audit_log)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.AuditEntry;

public interface AuditDao {

    /** @return identifiant genere */
    long insert(AuditEntry entry);
}
