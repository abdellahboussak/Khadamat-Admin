/*
 * Projet : KHADAMAT
 * Fichier : ReportServiceTest.java
 * Description : Tests unitaires du traitement des signalements avec de faux DAO en memoire
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditDao;
import com.khadamat.admin.dao.BookingDao;
import com.khadamat.admin.dao.MessageDao;
import com.khadamat.admin.dao.ReportDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.exception.BusinessRuleException;
import com.khadamat.admin.exception.NotFoundException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.AuditEntry;
import com.khadamat.admin.model.BookingStatus;
import com.khadamat.admin.model.BookingView;
import com.khadamat.admin.model.ChatMessage;
import com.khadamat.admin.model.ReportDetail;
import com.khadamat.admin.model.ReportKind;
import com.khadamat.admin.model.ReportStatus;
import com.khadamat.admin.model.ReportView;
import com.khadamat.admin.model.StatusChange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 10, 0);

    private final Map<Long, ReportView> store = new HashMap<>();
    private final List<AuditEntry> audits = new ArrayList<>();
    private ReportService service;

    @BeforeEach
    void setUp() {
        ReportDao reportDao = new ReportDao() {
            @Override
            public List<ReportView> search(ReportStatus status) {
                return store.values().stream().filter(r -> status == null || r.status() == status).toList();
            }

            @Override
            public Optional<ReportView> findById(long id) {
                return Optional.ofNullable(store.get(id));
            }

            @Override
            public int review(long id, ReportStatus status, String note, LocalDateTime closedAt) {
                ReportView r = store.get(id);
                store.put(id, new ReportView(r.id(), r.kind(), r.reason(), r.details(), status, note, r.bookingId(),
                        r.reporterName(), r.reportedName(), r.createdAt(), closedAt));
                return 1;
            }
        };
        BookingDao bookingDao = new BookingDao() {
            @Override
            public List<BookingView> search(BookingStatus s, LocalDate f, LocalDate t, String text) {
                return List.of();
            }

            @Override
            public Optional<BookingView> findById(long id) {
                return id == 10 ? Optional.of(new BookingView(10, "Salma Bennani", "Plomberie R", "Fuite", NOW, NOW,
                        BookingStatus.COMPLETED, BigDecimal.TEN, null, null, null, NOW)) : Optional.empty();
            }

            @Override
            public List<StatusChange> findHistory(long id) {
                return List.of();
            }
        };
        MessageDao messageDao = id -> List.of(new ChatMessage("Salma Bennani", "Bonjour", NOW));
        AuditDao auditDao = entry -> {
            audits.add(entry);
            return audits.size();
        };
        service = new ReportService(reportDao, bookingDao, messageDao, new AuditService(auditDao, CLOCK),
                TransactionRunner.NONE, CLOCK);
        store.put(1L, report(1, ReportStatus.OPEN, 10L));
        store.put(2L, report(2, ReportStatus.CLOSED, null));
    }

    @Test
    void passerEnExamenSansNoteEstPermis() {
        service.review(1, 1, ReportStatus.IN_REVIEW, "  ");
        assertEquals(ReportStatus.IN_REVIEW, store.get(1L).status());
        assertNull(store.get(1L).adminNote());
        assertNull(store.get(1L).closedAt());
        assertEquals("REPORT_IN_REVIEW", audits.get(0).action());
    }

    @Test
    void cloturerExigeUneNoteEtPoseLaDate() {
        assertThrows(ValidationException.class, () -> service.review(1, 1, ReportStatus.CLOSED, " "));
        assertThrows(ValidationException.class, () -> service.review(1, 1, ReportStatus.CLOSED, "x".repeat(501)));
        assertEquals(ReportStatus.OPEN, store.get(1L).status());
        service.review(1, 1, ReportStatus.CLOSED, " Avertissement envoyé ");
        assertEquals(ReportStatus.CLOSED, store.get(1L).status());
        assertEquals("Avertissement envoyé", store.get(1L).adminNote());
        assertEquals(NOW, store.get(1L).closedAt());
        assertEquals("REPORT_CLOSED", audits.get(0).action());
    }

    @Test
    void signalementCloturePlusModifiable() {
        assertThrows(BusinessRuleException.class, () -> service.review(1, 2, ReportStatus.IN_REVIEW, "x"));
        assertTrue(audits.isEmpty());
    }

    @Test
    void retourAOuvertInterdit() {
        assertThrows(BusinessRuleException.class, () -> service.review(1, 1, ReportStatus.OPEN, "x"));
        assertThrows(BusinessRuleException.class, () -> service.review(1, 1, null, "x"));
    }

    @Test
    void signalementInconnu() {
        assertThrows(NotFoundException.class, () -> service.review(1, 99, ReportStatus.CLOSED, "x"));
        assertThrows(NotFoundException.class, () -> service.details(99));
    }

    @Test
    void detailAvecReservationEtChat() {
        ReportDetail detail = service.details(1);
        assertEquals(10L, detail.booking().id());
        assertEquals(1, detail.messages().size());
    }

    @Test
    void detailSansReservationNeCrashePas() {
        ReportDetail detail = service.details(2);
        assertNull(detail.booking());
        assertTrue(detail.messages().isEmpty());
    }

    private static ReportView report(long id, ReportStatus status, Long bookingId) {
        return new ReportView(id, ReportKind.REPORT, "Comportement", null, status, null, bookingId, "Salma Bennani",
                "Rachid El Amrani", NOW.minusDays(1), null);
    }
}
