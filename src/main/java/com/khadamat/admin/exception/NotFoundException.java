/*
 * Projet : KHADAMAT
 * Fichier : NotFoundException.java
 * Description : Element introuvable en base
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.exception;

/** L'element demande (utilisateur, signalement...) n'existe pas. */
public class NotFoundException extends KhadamatException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
