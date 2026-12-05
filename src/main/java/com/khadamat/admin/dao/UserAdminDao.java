/*
 * Projet : KHADAMAT
 * Fichier : UserAdminDao.java
 * Description : Contrat d'acces aux utilisateurs pour l'administration (recherche, statut, jetons)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.model.UserSummary;

import java.util.List;
import java.util.Optional;

public interface UserAdminDao {

    /** @param text recherche libre dans nom, e-mail, telephone ("" = pas de filtre) ; role/status null = tous */
    List<UserSummary> search(String text, Role role, UserStatus status);

    Optional<UserSummary> findById(long userId);

    /** @return nombre de lignes modifiees */
    int updateStatus(long userId, UserStatus status);

    /** Invalide les sessions ouvertes (refresh_tokens) de l'utilisateur ; @return nombre de jetons revoques */
    int revokeRefreshTokens(long userId);
}
