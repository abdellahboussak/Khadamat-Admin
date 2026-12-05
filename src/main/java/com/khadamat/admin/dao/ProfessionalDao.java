/*
 * Projet : KHADAMAT
 * Fichier : ProfessionalDao.java
 * Description : Contrat d'acces aux professionnels pour la verification de profil
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.PendingVerification;
import com.khadamat.admin.model.VerificationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ProfessionalDao {

    List<PendingVerification> findPending();

    Optional<VerificationStatus> findVerificationStatus(long professionalId);

    /** Passe PENDING a VERIFIED ; @return 0 si la demande n'est plus en attente (deja traitee). */
    int markVerified(long professionalId, LocalDateTime verifiedAt);

    /** Passe PENDING a REJECTED avec un motif ; @return 0 si la demande n'est plus en attente. */
    int markRejected(long professionalId, String note);
}
