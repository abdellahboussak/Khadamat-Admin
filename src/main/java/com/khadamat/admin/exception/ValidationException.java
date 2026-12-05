/*
 * Projet : KHADAMAT
 * Fichier : ValidationException.java
 * Description : Donnee saisie invalide (champ vide, format incorrect...)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.exception;

/** Saisie invalide detectee avant tout acces a la base. */
public class ValidationException extends KhadamatException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
