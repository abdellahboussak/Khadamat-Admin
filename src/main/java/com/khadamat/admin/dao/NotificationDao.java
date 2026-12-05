/*
 * Projet : KHADAMAT
 * Fichier : NotificationDao.java
 * Description : Contrat d'insertion de notifications destinees aux utilisateurs de l'application
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

public interface NotificationDao {

    void insert(long userId, String type, String title, String body);
}
