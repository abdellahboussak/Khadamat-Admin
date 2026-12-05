/*
 * Projet : KHADAMAT
 * Fichier : AuditService.java
 * Description : Enregistrement des actions de l'administrateur dans le journal d'audit
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditDao;
import com.khadamat.admin.model.AuditEntry;

import java.time.Clock;
import java.time.LocalDateTime;

public class AuditService {

    private final AuditDao dao;
    private final Clock clock;

    public AuditService(AuditDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock;
    }

    public void log(long adminId, String action, String targetType, Long targetId, String details) {
        dao.insert(new AuditEntry(0, adminId, action, targetType, targetId, details, LocalDateTime.now(clock)));
    }
}
