/*
 * Projet : KHADAMAT
 * Fichier : ConfigException.java
 * Description : Fichier de configuration db.properties absent ou invalide
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.exception;

/** Configuration locale manquante ou incorrecte. */
public class ConfigException extends KhadamatException {

    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
