/*
 * Projet : KHADAMAT
 * Fichier : AuditLogService.java
 * Description : Consultation du journal d'audit : liste filtree des dernieres actions
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditQueryDao;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.AuditView;

import java.util.List;

public class AuditLogService {

    public static final int MAX_ROWS = 1000;

    private final AuditQueryDao dao;

    public AuditLogService(AuditQueryDao dao) {
        this.dao = dao;
    }

    /** @param action code d'action ou null/vide pour toutes ; limit entre 1 et {@value #MAX_ROWS} */
    public List<AuditView> recent(String action, int limit) {
        if (limit < 1 || limit > MAX_ROWS) {
            throw new ValidationException("Le nombre de lignes doit etre compris entre 1 et " + MAX_ROWS + ".");
        }
        String code = action == null || action.isBlank() ? null : action.trim();
        return dao.find(code, limit);
    }

    public List<String> actions() {
        return dao.actions();
    }
}
