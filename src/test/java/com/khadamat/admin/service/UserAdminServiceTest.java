/*
 * Projet : KHADAMAT
 * Fichier : UserAdminServiceTest.java
 * Description : Tests unitaires de la gestion des comptes avec de faux DAO en memoire
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditDao;
import com.khadamat.admin.dao.UserAdminDao;
import com.khadamat.admin.dao.UserDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.exception.BusinessRuleException;
import com.khadamat.admin.exception.NotFoundException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.AuditEntry;
import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.User;
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.model.UserSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserAdminServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 10, 0);

    private final Map<Long, UserSummary> users = new HashMap<>();
    private final List<AuditEntry> audits = new ArrayList<>();
    private final List<Long> revoked = new ArrayList<>();
    private final Map<Long, String> loginStates = new HashMap<>();
    private UserAdminService service;

    @BeforeEach
    void setUp() {
        UserAdminDao dao = new UserAdminDao() {
            @Override
            public List<UserSummary> search(String text, Role role, UserStatus status) {
                return new ArrayList<>(users.values());
            }

            @Override
            public Optional<UserSummary> findById(long userId) {
                return Optional.ofNullable(users.get(userId));
            }

            @Override
            public int updateStatus(long userId, UserStatus status) {
                UserSummary u = users.get(userId);
                users.put(userId, new UserSummary(u.id(), u.role(), u.firstName(), u.lastName(), u.email(), u.phone(),
                        status, u.failedLoginAttempts(), u.lockedUntil(), u.createdAt()));
                return 1;
            }

            @Override
            public int revokeRefreshTokens(long userId) {
                revoked.add(userId);
                return 1;
            }
        };
        UserDao userDao = new UserDao() {
            @Override
            public Optional<User> findByEmail(String email) {
                return Optional.empty();
            }

            @Override
            public void updateLoginState(long userId, int failedAttempts, LocalDateTime lockedUntil) {
                loginStates.put(userId, failedAttempts + "/" + lockedUntil);
            }
        };
        AuditDao auditDao = entry -> {
            audits.add(entry);
            return audits.size();
        };
        service = new UserAdminService(dao, userDao, new AuditService(auditDao, CLOCK), TransactionRunner.NONE, CLOCK);
        users.put(1L, user(1, Role.ADMIN, UserStatus.ACTIVE, 0, null));
        users.put(2L, user(2, Role.CLIENT, UserStatus.ACTIVE, 0, null));
        users.put(3L, user(3, Role.PROFESSIONAL, UserStatus.SUSPENDED, 0, null));
    }

    @Test
    void suspendreUnClientCoupeLesSessionsEtJournalise() {
        service.suspend(1, 2);
        assertEquals(UserStatus.SUSPENDED, users.get(2L).status());
        assertEquals(List.of(2L), revoked);
        assertEquals("USER_SUSPENDED", audits.get(0).action());
    }

    @Test
    void impossibleDeSeSuspendreSoiMeme() {
        assertThrows(BusinessRuleException.class, () -> service.suspend(1, 1));
    }

    @Test
    void impossibleDeSuspendreUnAutreAdmin() {
        users.put(4L, user(4, Role.ADMIN, UserStatus.ACTIVE, 0, null));
        assertThrows(BusinessRuleException.class, () -> service.suspend(1, 4));
    }

    @Test
    void impossibleDeSuspendreUnCompteDejaSuspendu() {
        assertThrows(BusinessRuleException.class, () -> service.suspend(1, 3));
        assertTrue(audits.isEmpty());
        assertTrue(revoked.isEmpty());
    }

    @Test
    void utilisateurInconnu() {
        assertThrows(NotFoundException.class, () -> service.suspend(1, 99));
        assertThrows(NotFoundException.class, () -> service.reactivate(1, 99));
        assertThrows(NotFoundException.class, () -> service.unlock(1, 99));
    }

    @Test
    void reactiverUnCompteSuspendu() {
        service.reactivate(1, 3);
        assertEquals(UserStatus.ACTIVE, users.get(3L).status());
        assertEquals("USER_REACTIVATED", audits.get(0).action());
    }

    @Test
    void reactiverUnCompteActifRefuse() {
        assertThrows(BusinessRuleException.class, () -> service.reactivate(1, 2));
    }

    @Test
    void deverrouillerUnCompteVerrouille() {
        users.put(2L, user(2, Role.CLIENT, UserStatus.ACTIVE, 0, NOW.plusMinutes(10)));
        service.unlock(1, 2);
        assertEquals("0/null", loginStates.get(2L));
        assertEquals("USER_UNLOCKED", audits.get(0).action());
    }

    @Test
    void deverrouillerUnCompteAvecEchecsSeulement() {
        users.put(2L, user(2, Role.CLIENT, UserStatus.ACTIVE, 3, null));
        service.unlock(1, 2);
        assertEquals("0/null", loginStates.get(2L));
    }

    @Test
    void deverrouillerUnCompteLibreRefuse() {
        users.put(2L, user(2, Role.CLIENT, UserStatus.ACTIVE, 0, NOW.minusMinutes(1)));
        assertThrows(BusinessRuleException.class, () -> service.unlock(1, 2));
    }

    @Test
    void rechercheTropLongueRefusee() {
        assertThrows(ValidationException.class, () -> service.search("x".repeat(101), null, null));
        assertEquals(3, service.search(null, null, null).size());
    }

    private static UserSummary user(long id, Role role, UserStatus status, int failed, LocalDateTime lockedUntil) {
        return new UserSummary(id, role, "Prenom" + id, "Nom" + id, "u" + id + "@khadamat.ma", "06000000" + id,
                status, failed, lockedUntil, NOW.minusDays(30));
    }
}
