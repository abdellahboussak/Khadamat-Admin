/*
 * Projet : KHADAMAT
 * Fichier : KhadamatException.java
 * Description : Exception de base de l'application d'administration (non verifiee)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.exception;

/** Racine de toutes les exceptions metier : le message est destine a etre affiche a l'administrateur. */
public class KhadamatException extends RuntimeException {

    public KhadamatException(String message) {
        super(message);
    }

    public KhadamatException(String message, Throwable cause) {
        super(message, cause);
    }
}
