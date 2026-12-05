/*
 * Projet : KHADAMAT
 * Fichier : AuthException.java
 * Description : Echec d'authentification ou acces refuse
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.exception;

/** Identifiants incorrects, compte verrouille/suspendu ou role insuffisant. */
public class AuthException extends KhadamatException {

    public AuthException(String message) {
        super(message);
    }

    public AuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
