/*
 * Projet : KHADAMAT
 * Fichier : PasswordChecker.java
 * Description : Verification d'un mot de passe en clair contre son hash
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.security;

@FunctionalInterface
public interface PasswordChecker {

    boolean matches(String rawPassword, String storedHash);
}
