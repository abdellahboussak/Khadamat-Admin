/*
 * Projet : KHADAMAT
 * Fichier : UserSummary.java
 * Description : Ligne de la liste des utilisateurs (sans mot de passe)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.time.LocalDateTime;

public record UserSummary(long id, Role role, String firstName, String lastName, String email, String phone,
                          UserStatus status, int failedLoginAttempts, LocalDateTime lockedUntil,
                          LocalDateTime createdAt) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
