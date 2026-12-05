/*
 * Projet : KHADAMAT
 * Fichier : PhotoState.java
 * Description : Etat de lecture des photos de verification
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

public enum PhotoState {
    /** Photos dechiffrees, pretes a etre affichees. */
    READY,
    /** Cle CIN absente de db.properties : les photos restent chiffrees. */
    NO_KEY,
    /** Cle incorrecte ou donnees corrompues. */
    UNREADABLE
}
