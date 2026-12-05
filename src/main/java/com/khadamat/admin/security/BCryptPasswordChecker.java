/*
 * Projet : KHADAMAT
 * Fichier : BCryptPasswordChecker.java
 * Description : Verification BCrypt compatible avec les hashes $2a$ generes par Spring Security
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.security;

import org.mindrot.jbcrypt.BCrypt;

public class BCryptPasswordChecker implements PasswordChecker {

    @Override
    public boolean matches(String rawPassword, String storedHash) {
        try {
            return BCrypt.checkpw(rawPassword, storedHash);
        } catch (IllegalArgumentException e) {
            return false; // hash mal forme : on refuse simplement la connexion
        }
    }
}
