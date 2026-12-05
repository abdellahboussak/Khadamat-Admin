/*
 * Projet : KHADAMAT
 * Fichier : BookingDao.java
 * Description : Contrat d'acces aux reservations (lecture seule) et a leur historique
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.BookingStatus;
import com.khadamat.admin.model.BookingView;
import com.khadamat.admin.model.StatusChange;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingDao {

    /**
     * @param status null = tous ; from/to = bornes incluses sur la date de la prestation (null = sans borne) ;
     *               text = recherche dans client, professionnel, service ("" = sans filtre)
     */
    List<BookingView> search(BookingStatus status, LocalDate from, LocalDate to, String text);

    Optional<BookingView> findById(long bookingId);

    List<StatusChange> findHistory(long bookingId);
}
