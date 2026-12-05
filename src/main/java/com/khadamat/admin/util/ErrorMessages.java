/*
 * Projet : KHADAMAT
 * Fichier : ErrorMessages.java
 * Description : Transforme une exception en message lisible pour l'administrateur
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import com.khadamat.admin.exception.KhadamatException;

public final class ErrorMessages {

    private ErrorMessages() {
    }

    public static String of(Throwable error) {
        if (error instanceof KhadamatException) {
            return error.getMessage();
        }
        return "Erreur inattendue : " + error;
    }
}
