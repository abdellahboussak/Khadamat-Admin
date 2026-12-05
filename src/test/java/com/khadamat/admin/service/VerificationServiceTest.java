/*
 * Projet : KHADAMAT
 * Fichier : VerificationServiceTest.java
 * Description : Tests unitaires de la verification des professionnels avec de faux DAO en memoire
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditDao;
import com.khadamat.admin.dao.NotificationDao;
import com.khadamat.admin.dao.ProfessionalDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.exception.BusinessRuleException;
import com.khadamat.admin.exception.NotFoundException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.AuditEntry;
import com.khadamat.admin.model.PendingVerification;
import com.khadamat.admin.model.VerificationStatus;
import com.khadamat.admin.model.VerificationView;
import com.khadamat.admin.security.CinCrypto;
import com.khadamat.admin.security.TestVectors;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VerificationServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);
    private static final String KEY = TestVectors.CIN_KEY;

    private final Map<Long, VerificationStatus> statuses = new HashMap<>();
    private final List<PendingVerification> pending = new ArrayList<>();
    private final List<String> notifications = new ArrayList<>();
    private final List<AuditEntry> audits = new ArrayList<>();
    private final Map<Long, String> notes = new HashMap<>();
    private int updateResult = 1;
    private VerificationService service;

    @BeforeEach
    void setUp() {
        service = build(new CinCrypto(KEY));
        statuses.put(4L, VerificationStatus.PENDING);
        statuses.put(5L, VerificationStatus.VERIFIED);
    }

    private VerificationService build(CinCrypto crypto) {
        ProfessionalDao dao = new ProfessionalDao() {
            @Override
            public List<PendingVerification> findPending() {
                return pending;
            }

            @Override
            public Optional<VerificationStatus> findVerificationStatus(long id) {
                return Optional.ofNullable(statuses.get(id));
            }

            @Override
            public int markVerified(long id, LocalDateTime at) {
                if (updateResult > 0) {
                    statuses.put(id, VerificationStatus.VERIFIED);
                }
                return updateResult;
            }

            @Override
            public int markRejected(long id, String note) {
                if (updateResult > 0) {
                    statuses.put(id, VerificationStatus.REJECTED);
                    notes.put(id, note);
                }
                return updateResult;
            }
        };
        NotificationDao notificationDao = (userId, type, title, body) -> notifications.add(userId + "|" + type + "|" + body);
        AuditDao auditDao = entry -> {
            audits.add(entry);
            return audits.size();
        };
        return new VerificationService(dao, notificationDao, crypto, new AuditService(auditDao, CLOCK),
                TransactionRunner.NONE, CLOCK);
    }

    @Test
    void approuverNotifieEtJournalise() {
        service.approve(1, 4);
        assertEquals(VerificationStatus.VERIFIED, statuses.get(4L));
        assertEquals(1, notifications.size());
        assertTrue(notifications.get(0).startsWith("4|VERIFICATION_APPROVED|"));
        assertEquals("VERIFICATION_APPROVED", audits.get(0).action());
    }

    @Test
    void approuverUneDemandeDejaTraiteeRefuseSansNotification() {
        assertThrows(BusinessRuleException.class, () -> service.approve(1, 5));
        assertTrue(notifications.isEmpty());
        assertTrue(audits.isEmpty());
    }

    @Test
    void courseDeConcurrenceNeNotifiePasDeuxFois() {
        updateResult = 0; // un autre administrateur a traite la demande entre la lecture et l'ecriture
        assertThrows(BusinessRuleException.class, () -> service.approve(1, 4));
        assertTrue(notifications.isEmpty());
    }

    @Test
    void professionnelInconnu() {
        assertThrows(NotFoundException.class, () -> service.approve(1, 99));
        assertThrows(NotFoundException.class, () -> service.reject(1, 99, "motif"));
    }

    @Test
    void refuserExigeUnMotif() {
        assertThrows(ValidationException.class, () -> service.reject(1, 4, "   "));
        assertThrows(ValidationException.class, () -> service.reject(1, 4, null));
        assertThrows(ValidationException.class, () -> service.reject(1, 4, "x".repeat(151)));
        assertEquals(VerificationStatus.PENDING, statuses.get(4L));
    }

    @Test
    void refuserEnregistreLeMotifEtNotifie() {
        service.reject(1, 4, "  CIN illisible ");
        assertEquals("CIN illisible", notes.get(4L));
        assertTrue(notifications.get(0).contains("CIN illisible"));
        assertEquals("VERIFICATION_REJECTED", audits.get(0).action());
    }

    @Test
    void motifMaximalTientDansLaNotification() {
        service.reject(1, 4, "x".repeat(150));
        assertTrue(notifications.get(0).length() < 255);
    }

    @Test
    void cinAffichee_masqueeOuIllisibleSelonLaCle() {
        String valid = TestVectors.CIN_AB123456;
        pending.add(new PendingVerification(4, "Rachid", "El Amrani", "Plomberie R", "Casablanca", "0600000004",
                "r@khadamat.ma", valid));
        pending.add(new PendingVerification(6, "Mohamed", "Chraibi", "MC", "Rabat", "0600000006", "m@khadamat.ma", null));
        pending.add(new PendingVerification(7, "Said", "Ouazzani", "SO", "Fes", "0600000007", "s@khadamat.ma", "corrompu"));

        List<VerificationView> withKey = service.listPending();
        assertEquals("AB123456", withKey.get(0).cin());
        assertEquals(VerificationService.CIN_MISSING, withKey.get(1).cin());
        assertEquals(VerificationService.CIN_UNREADABLE, withKey.get(2).cin());

        List<VerificationView> noKey = build(null).listPending();
        assertEquals(VerificationService.CIN_NO_KEY, noKey.get(0).cin());
        assertEquals(VerificationService.CIN_MISSING, noKey.get(1).cin());
    }

    @Test
    void listeVideSansErreur() {
        assertTrue(service.listPending().isEmpty());
    }
}
