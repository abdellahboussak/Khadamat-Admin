/*
 * Projet : KHADAMAT
 * Fichier : BusinessRuleException.java
 * Description : Regle metier violee (ex. demande deja traitee)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.exception;

/** Une regle de gestion de Khadamat interdit l'operation demandee. */
public class BusinessRuleException extends KhadamatException {

    public BusinessRuleException(String message) {
        super(message);
    }

    public BusinessRuleException(String message, Throwable cause) {
        super(message, cause);
    }
}
