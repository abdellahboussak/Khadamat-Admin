/*
 * Projet : KHADAMAT
 * Fichier : BookingServiceTest.java
 * Description : Tests unitaires des filtres de la liste des reservations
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
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingServiceTest {

    private final List<Object[]> calls = new ArrayList<>();
    private final BookingService service = new BookingService(new BookingDao() {
        @Override
        public List<BookingView> search(BookingStatus status, LocalDate from, LocalDate to, String text) {
            calls.add(new Object[]{status, from, to, text});
            return List.of();
        }

        @Override
        public Optional<BookingView> findById(long id) {
            return Optional.empty();
        }

        @Override
        public List<StatusChange> findHistory(long id) {
            return List.of();
        }
    });

    @Test
    void filtresVidesDonnentAucuneBorne() {
        service.search(null, "", "  ", null);
        assertNull(calls.get(0)[1]);
        assertNull(calls.get(0)[2]);
        assertEquals("", calls.get(0)[3]);
    }

    @Test
    void datesSaisiesSontAnalysees() {
        service.search(BookingStatus.COMPLETED, "01/12/2026", "05/12/2026", " rachid ");
        assertEquals(LocalDate.of(2026, 12, 1), calls.get(0)[1]);
        assertEquals(LocalDate.of(2026, 12, 5), calls.get(0)[2]);
        assertEquals("rachid", calls.get(0)[3]);
    }

    @Test
    void dateInvalideOuInexistanteRefusee() {
        assertThrows(ValidationException.class, () -> service.search(null, "2026-12-01", "", ""));
        assertThrows(ValidationException.class, () -> service.search(null, "31/02/2026", "", ""));
        assertThrows(ValidationException.class, () -> service.search(null, "abc", "", ""));
        assertEquals(0, calls.size());
    }

    @Test
    void debutApresFinRefuse() {
        assertThrows(ValidationException.class, () -> service.search(null, "06/12/2026", "05/12/2026", ""));
    }

    @Test
    void rechercheTropLongueRefusee() {
        assertThrows(ValidationException.class, () -> service.search(null, "", "", "x".repeat(101)));
    }
}
