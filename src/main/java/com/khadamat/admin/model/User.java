/*
 * Projet : KHADAMAT
 * Fichier : User.java
 * Description : Utilisateur de la table users (lecture seule pour l'authentification)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.time.LocalDateTime;

public record User(long id, Role role, String firstName, String lastName, String email, String phone,
                   String passwordHash, UserStatus status, int failedLoginAttempts, LocalDateTime lockedUntil) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
