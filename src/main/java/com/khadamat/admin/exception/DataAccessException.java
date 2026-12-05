/*
 * Projet : KHADAMAT
 * Fichier : DataAccessException.java
 * Description : Erreur d'acces a la base de donnees (enveloppe une SQLException)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.exception;

/** Echec SQL ou connexion MySQL impossible ; la cause technique est conservee dans getCause(). */
public class DataAccessException extends KhadamatException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
