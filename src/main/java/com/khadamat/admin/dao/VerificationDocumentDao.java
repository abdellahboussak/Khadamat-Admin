/*
 * Projet : KHADAMAT
 * Fichier : VerificationDocumentDao.java
 * Description : Contrat d'acces aux photos de verification (lecture et suppression apres decision)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.VerificationDocuments;

import java.util.Optional;

public interface VerificationDocumentDao {

    /** Sans photos : utilise quand la table n'existe pas ou dans les tests. */
    VerificationDocumentDao NONE = new VerificationDocumentDao() {
        @Override
        public boolean isAvailable() {
            return false;
        }

        @Override
        public Optional<VerificationDocuments> find(long professionalId) {
            return Optional.empty();
        }

        @Override
        public void delete(long professionalId) {
            // rien a supprimer
        }
    };

    /** La table verification_documents est creee par la migration V4 du backend : elle peut ne pas exister encore. */
    boolean isAvailable();

    Optional<VerificationDocuments> find(long professionalId);

    void delete(long professionalId);
}
