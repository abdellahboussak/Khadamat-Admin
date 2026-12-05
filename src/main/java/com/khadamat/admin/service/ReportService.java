/*
 * Projet : KHADAMAT
 * Fichier : ReportService.java
 * Description : Traitement des signalements : liste, detail avec reservation et chat, passage en examen, cloture
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.BookingDao;
import com.khadamat.admin.dao.MessageDao;
import com.khadamat.admin.dao.ReportDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.exception.BusinessRuleException;
import com.khadamat.admin.exception.NotFoundException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.BookingView;
import com.khadamat.admin.model.ChatMessage;
import com.khadamat.admin.model.ReportDetail;
import com.khadamat.admin.model.ReportStatus;
import com.khadamat.admin.model.ReportView;
import com.khadamat.admin.util.Validators;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class ReportService {

    static final int MAX_NOTE_LENGTH = 500;

    private final ReportDao reports;
    private final BookingDao bookings;
    private final MessageDao messages;
    private final AuditService audit;
    private final TransactionRunner tx;
    private final Clock clock;

    public ReportService(ReportDao reports, BookingDao bookings, MessageDao messages, AuditService audit,
                         TransactionRunner tx, Clock clock) {
        this.reports = reports;
        this.bookings = bookings;
        this.messages = messages;
        this.audit = audit;
        this.tx = tx;
        this.clock = clock;
    }

    public List<ReportView> list(ReportStatus status) {
        return reports.search(status);
    }

    public ReportDetail details(long reportId) {
        ReportView report = load(reportId);
        BookingView booking = null;
        List<ChatMessage> chat = List.of();
        if (report.bookingId() != null) {
            booking = bookings.findById(report.bookingId()).orElse(null);
            chat = messages.findByBooking(report.bookingId());
        }
        return new ReportDetail(report, booking, chat);
    }

    /**
     * OPEN -> IN_REVIEW ou CLOSED ; IN_REVIEW -> IN_REVIEW (mise a jour de la note) ou CLOSED.
     * Un signalement clos ne change plus. La cloture exige une note (trace de la decision).
     */
    public void review(long adminId, long reportId, ReportStatus newStatus, String note) {
        if (newStatus == null || newStatus == ReportStatus.OPEN) {
            throw new BusinessRuleException("Un signalement ne peut pas revenir à l'état « ouvert ».");
        }
        String cleanNote;
        if (newStatus == ReportStatus.CLOSED) {
            cleanNote = Validators.requireMaxLength("La note de clôture", note, MAX_NOTE_LENGTH);
        } else if (Validators.isBlank(note)) {
            cleanNote = null;
        } else if (note.trim().length() > MAX_NOTE_LENGTH) {
            throw new ValidationException("La note ne doit pas dépasser " + MAX_NOTE_LENGTH + " caractères.");
        } else {
            cleanNote = note.trim();
        }

        ReportView current = load(reportId);
        if (current.status() == ReportStatus.CLOSED) {
            throw new BusinessRuleException("Ce signalement est déjà clôturé.");
        }
        LocalDateTime closedAt = newStatus == ReportStatus.CLOSED ? LocalDateTime.now(clock) : null;
        tx.inTransaction(() -> {
            if (reports.review(reportId, newStatus, cleanNote, closedAt) == 0) {
                throw new NotFoundException("Signalement introuvable.");
            }
            audit.log(adminId, newStatus == ReportStatus.CLOSED ? "REPORT_CLOSED" : "REPORT_IN_REVIEW", "REPORT",
                    reportId, cleanNote);
        });
    }

    private ReportView load(long reportId) {
        return reports.findById(reportId).orElseThrow(() -> new NotFoundException("Signalement introuvable."));
    }
}
