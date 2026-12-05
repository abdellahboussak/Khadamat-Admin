/*
 * Projet : KHADAMAT
 * Fichier : VerificationService.java
 * Description : Verification des professionnels : liste des demandes, approbation, refus (memes regles que le backend)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.NotificationDao;
import com.khadamat.admin.dao.ProfessionalDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.exception.BusinessRuleException;
import com.khadamat.admin.exception.NotFoundException;
import com.khadamat.admin.model.PendingVerification;
import com.khadamat.admin.model.VerificationStatus;
import com.khadamat.admin.model.VerificationView;
import com.khadamat.admin.security.CinCrypto;
import com.khadamat.admin.util.Validators;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class VerificationService {

    /** Le motif est recopie dans la notification (VARCHAR 255) : on le limite pour que tout tienne. */
    static final int MAX_NOTE_LENGTH = 150;

    static final String CIN_MISSING = "Non fournie";
    static final String CIN_NO_KEY = "Masquée (clé CIN non configurée)";
    static final String CIN_UNREADABLE = "Illisible (clé CIN incorrecte)";

    private final ProfessionalDao professionals;
    private final NotificationDao notifications;
    private final CinCrypto cinCrypto; // null = cle absente : les CIN restent masquees
    private final AuditService audit;
    private final TransactionRunner tx;
    private final Clock clock;

    public VerificationService(ProfessionalDao professionals, NotificationDao notifications, CinCrypto cinCrypto,
                               AuditService audit, TransactionRunner tx, Clock clock) {
        this.professionals = professionals;
        this.notifications = notifications;
        this.cinCrypto = cinCrypto;
        this.audit = audit;
        this.tx = tx;
        this.clock = clock;
    }

    public List<VerificationView> listPending() {
        return professionals.findPending().stream().map(this::toView).toList();
    }

    public void approve(long adminId, long professionalId) {
        requirePending(professionalId);
        tx.inTransaction(() -> {
            if (professionals.markVerified(professionalId, LocalDateTime.now(clock)) == 0) {
                throw notPending();
            }
            notifications.insert(professionalId, "VERIFICATION_APPROVED", "Profil vérifié",
                    "Félicitations ! Votre profil est vérifié et visible par les clients.");
            audit.log(adminId, "VERIFICATION_APPROVED", "PROFESSIONAL", professionalId, null);
        });
    }

    public void reject(long adminId, long professionalId, String note) {
        String cleanNote = Validators.requireMaxLength("Le motif de refus", note, MAX_NOTE_LENGTH);
        requirePending(professionalId);
        tx.inTransaction(() -> {
            if (professionals.markRejected(professionalId, cleanNote) == 0) {
                throw notPending();
            }
            notifications.insert(professionalId, "VERIFICATION_REJECTED", "Vérification refusée",
                    "Votre demande a été refusée : " + cleanNote + ". Vous pouvez la soumettre à nouveau.");
            audit.log(adminId, "VERIFICATION_REJECTED", "PROFESSIONAL", professionalId, cleanNote);
        });
    }

    private void requirePending(long professionalId) {
        VerificationStatus status = professionals.findVerificationStatus(professionalId)
                .orElseThrow(() -> new NotFoundException("Professionnel introuvable."));
        if (status != VerificationStatus.PENDING) {
            throw notPending();
        }
    }

    private static BusinessRuleException notPending() {
        return new BusinessRuleException("Ce professionnel n'a pas de demande en attente.");
    }

    private VerificationView toView(PendingVerification p) {
        return new VerificationView(p.professionalId(), p.firstName() + " " + p.lastName(), p.businessName(),
                p.city(), p.phone(), p.email(), readCin(p.cinEncrypted()));
    }

    private String readCin(String encrypted) {
        if (encrypted == null || encrypted.isBlank()) {
            return CIN_MISSING;
        }
        if (cinCrypto == null) {
            return CIN_NO_KEY;
        }
        try {
            return cinCrypto.decrypt(encrypted);
        } catch (IllegalStateException e) {
            return CIN_UNREADABLE;
        }
    }
}
