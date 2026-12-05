/*
 * Projet : KHADAMAT
 * Fichier : BookingService.java
 * Description : Consultation des reservations (lecture seule) : filtres, dates saisies, historique des statuts
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.BookingDao;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.BookingStatus;
import com.khadamat.admin.model.BookingView;
import com.khadamat.admin.model.StatusChange;
import com.khadamat.admin.util.Formats;

import java.time.LocalDate;
import java.util.List;

public class BookingService {

    static final int MAX_SEARCH_LENGTH = 100;

    private final BookingDao dao;

    public BookingService(BookingDao dao) {
        this.dao = dao;
    }

    /** @param fromText/toText dates au format jj/mm/aaaa (vides = sans borne) */
    public List<BookingView> search(BookingStatus status, String fromText, String toText, String text) {
        LocalDate from = Formats.parseDate("La date de début", fromText);
        LocalDate to = Formats.parseDate("La date de fin", toText);
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException("La date de début doit précéder la date de fin.");
        }
        String clean = text == null ? "" : text.trim();
        if (clean.length() > MAX_SEARCH_LENGTH) {
            throw new ValidationException("La recherche ne doit pas dépasser " + MAX_SEARCH_LENGTH + " caractères.");
        }
        return dao.search(status, from, to, clean);
    }

    public List<StatusChange> history(long bookingId) {
        return dao.findHistory(bookingId);
    }
}
