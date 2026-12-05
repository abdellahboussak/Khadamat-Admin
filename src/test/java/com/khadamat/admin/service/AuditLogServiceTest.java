/*
 * Projet : KHADAMAT
 * Fichier : AuditLogServiceTest.java
 * Description : Tests unitaires de la consultation du journal d'audit
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditQueryDao;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.AuditView;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuditLogServiceTest {

    private final List<String> calls = new ArrayList<>();
    private final AuditQueryDao dao = new AuditQueryDao() {
        @Override
        public List<AuditView> find(String action, int limit) {
            calls.add(action + "/" + limit);
            return List.of(new AuditView(1, "Karim Admin", "LOGIN", "USER", 1L, null, LocalDateTime.of(2026, 12, 5, 9, 0)));
        }

        @Override
        public List<String> actions() {
            return List.of("LOGIN", "USER_SUSPENDED");
        }
    };
    private final AuditLogService service = new AuditLogService(dao);

    @Test
    void blankActionMeansAllActions() {
        service.recent("  ", 50);
        service.recent(null, 50);
        assertEquals(List.of("null/50", "null/50"), calls);
    }

    @Test
    void actionIsTrimmedAndPassedToDao() {
        assertEquals(1, service.recent(" LOGIN ", 10).size());
        assertEquals(List.of("LOGIN/10"), calls);
    }

    @Test
    void limitMustBeBetween1AndMax() {
        assertThrows(ValidationException.class, () -> service.recent(null, 0));
        assertThrows(ValidationException.class, () -> service.recent(null, AuditLogService.MAX_ROWS + 1));
    }

    @Test
    void actionsComeFromDao() {
        assertEquals(List.of("LOGIN", "USER_SUSPENDED"), service.actions());
    }
}
