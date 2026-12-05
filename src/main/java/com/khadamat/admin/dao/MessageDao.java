/*
 * Projet : KHADAMAT
 * Fichier : MessageDao.java
 * Description : Contrat de lecture des messages d'une reservation
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.ChatMessage;

import java.util.List;

public interface MessageDao {

    List<ChatMessage> findByBooking(long bookingId);
}
