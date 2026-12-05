/*
 * Projet : KHADAMAT
 * Fichier : UserDao.java
 * Description : Contrat d'acces aux utilisateurs (table users)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.User;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserDao {

    /** @param email adresse deja normalisee (minuscules, sans espaces) */
    Optional<User> findByEmail(String email);

    /** Met a jour le compteur d'echecs de connexion et la date de verrouillage (null = pas de verrou). */
    void updateLoginState(long userId, int failedAttempts, LocalDateTime lockedUntil);
}
