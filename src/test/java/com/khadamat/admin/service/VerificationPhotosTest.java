/*
 * Projet : KHADAMAT
 * Fichier : VerificationPhotosTest.java
 * Description : Tests unitaires des photos de verification : lecture, dechiffrement, score des noms, suppression apres decision
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditDao;
import com.khadamat.admin.dao.NotificationDao;
import com.khadamat.admin.dao.ProfessionalDao;
import com.khadamat.admin.dao.VerificationDocumentDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.model.PendingVerification;
import com.khadamat.admin.model.PhotoState;
import com.khadamat.admin.model.VerificationDocuments;
import com.khadamat.admin.model.VerificationPhotos;
import com.khadamat.admin.model.VerificationStatus;
import com.khadamat.admin.security.CinCrypto;
import com.khadamat.admin.security.TestVectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VerificationPhotosTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);
    private static final byte[] CARD = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13};
    private static final byte[] SELFIE = {9, 8, 7, 6, 5, 4, 3, 2, 1, 0, 1, 2, 3};

    private final CinCrypto crypto = new CinCrypto(TestVectors.CIN_KEY);
    private final Map<Long, VerificationDocuments> stored = new HashMap<>();
    private final Map<Long, VerificationStatus> statuses = new HashMap<>();
    private final List<Long> deleted = new ArrayList<>();
    private boolean tableAvailable = true;

    @BeforeEach
    void setUp() {
        statuses.put(4L, VerificationStatus.PENDING);
        stored.put(4L, new VerificationDocuments("EL OUALI Ahmed", crypto.encryptBytes(CARD),
                crypto.encryptBytes(SELFIE)));
    }

    private VerificationService service(CinCrypto cryptoToUse) {
        ProfessionalDao professionals = new ProfessionalDao() {
            @Override
            public List<PendingVerification> findPending() {
                return List.of();
            }

            @Override
            public Optional<VerificationStatus> findVerificationStatus(long id) {
                return Optional.ofNullable(statuses.get(id));
            }

            @Override
            public int markVerified(long id, LocalDateTime at) {
                statuses.put(id, VerificationStatus.VERIFIED);
                return 1;
            }

            @Override
            public int markRejected(long id, String note) {
                statuses.put(id, VerificationStatus.REJECTED);
                return 1;
            }
        };
        VerificationDocumentDao documents = new VerificationDocumentDao() {
            @Override
            public boolean isAvailable() {
                return tableAvailable;
            }

            @Override
            public Optional<VerificationDocuments> find(long id) {
                return Optional.ofNullable(stored.get(id));
            }

            @Override
            public void delete(long id) {
                deleted.add(id);
                stored.remove(id);
            }
        };
        NotificationDao notifications = (userId, type, title, body) -> { };
        AuditDao auditDao = entry -> 1L;
        return new VerificationService(professionals, documents, notifications, cryptoToUse,
                new AuditService(auditDao, CLOCK), TransactionRunner.NONE, CLOCK);
    }

    @Test
    void photosAreDecryptedAndTheNameScoreIsComputed() {
        VerificationPhotos photos = service(crypto).photos(4, "Ahmed El Ouali").orElseThrow();
        assertEquals(PhotoState.READY, photos.state());
        assertTrue(Arrays.equals(CARD, photos.cardImage()));
        assertTrue(Arrays.equals(SELFIE, photos.selfieImage()));
        assertEquals("EL OUALI Ahmed", photos.cardName());
        assertEquals(100, photos.nameScore());
    }

    @Test
    void differentNamesGiveALowScore() {
        VerificationPhotos photos = service(crypto).photos(4, "Karim Alaoui").orElseThrow();
        assertTrue(photos.nameScore() < 60, "score = " + photos.nameScore());
    }

    @Test
    void withoutCinKeyThePhotosStayHidden() {
        VerificationPhotos photos = service(null).photos(4, "Ahmed El Ouali").orElseThrow();
        assertEquals(PhotoState.NO_KEY, photos.state());
        assertNull(photos.cardImage());
        assertEquals(100, photos.nameScore());
    }

    @Test
    void wrongKeyIsReportedAsUnreadable() {
        VerificationPhotos photos = service(new CinCrypto("another-key-0123456789")).photos(4, "Ahmed El Ouali")
                .orElseThrow();
        assertEquals(PhotoState.UNREADABLE, photos.state());
        assertNull(photos.selfieImage());
    }

    @Test
    void noRowOrNoTableMeansNoPhotos() {
        assertTrue(service(crypto).photos(99, "Ahmed El Ouali").isEmpty());
        tableAvailable = false;
        assertTrue(service(crypto).photos(4, "Ahmed El Ouali").isEmpty());
    }

    @Test
    void photosAreDeletedWhenTheRequestIsApprovedOrRejected() {
        service(crypto).approve(1, 4);
        assertEquals(List.of(4L), deleted);
        assertFalse(stored.containsKey(4L));

        statuses.put(7L, VerificationStatus.PENDING);
        stored.put(7L, new VerificationDocuments("X Y Z", crypto.encryptBytes(CARD), crypto.encryptBytes(SELFIE)));
        service(crypto).reject(1, 7, "photo floue");
        assertEquals(List.of(4L, 7L), deleted);
    }

    @Test
    void approvalStillWorksWhenThePhotoTableDoesNotExistYet() {
        tableAvailable = false;
        service(crypto).approve(1, 4);
        assertEquals(VerificationStatus.VERIFIED, statuses.get(4L));
        assertTrue(deleted.isEmpty());
    }
}
