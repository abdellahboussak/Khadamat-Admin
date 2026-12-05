/*
 * Projet : KHADAMAT
 * Fichier : CategoryServiceTest.java
 * Description : Tests unitaires de la gestion des categories avec un faux DAO en memoire
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditDao;
import com.khadamat.admin.dao.CategoryDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.exception.BusinessRuleException;
import com.khadamat.admin.exception.NotFoundException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.AuditEntry;
import com.khadamat.admin.model.CategoryView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryServiceTest {

    private final Map<Integer, CategoryView> store = new LinkedHashMap<>();
    private final List<AuditEntry> audits = new ArrayList<>();
    private CategoryService service;

    @BeforeEach
    void setUp() {
        CategoryDao dao = new CategoryDao() {
            @Override
            public List<CategoryView> findAll() {
                return new ArrayList<>(store.values());
            }

            @Override
            public Optional<CategoryView> findById(int id) {
                return Optional.ofNullable(store.get(id));
            }

            @Override
            public boolean nameExists(String nameFr, int excludeId) {
                return store.values().stream().anyMatch(c -> c.id() != excludeId && c.nameFr().equalsIgnoreCase(nameFr));
            }

            @Override
            public int insert(String fr, String ar, String d, String icon) {
                int id = store.size() + 1;
                store.put(id, new CategoryView(id, fr, ar, d, icon, true, 0));
                return id;
            }

            @Override
            public int update(int id, String fr, String ar, String d, String icon) {
                CategoryView c = store.get(id);
                store.put(id, new CategoryView(id, fr, ar, d, icon, c.active(), c.serviceCount()));
                return 1;
            }

            @Override
            public int setActive(int id, boolean active) {
                CategoryView c = store.get(id);
                store.put(id, new CategoryView(id, c.nameFr(), c.nameAr(), c.description(), c.icon(), active,
                        c.serviceCount()));
                return 1;
            }
        };
        AuditDao auditDao = entry -> {
            audits.add(entry);
            return audits.size();
        };
        service = new CategoryService(dao, new AuditService(auditDao,
                Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC)), TransactionRunner.NONE);
        store.put(1, new CategoryView(1, "Plomberie", "سباكة", null, "ic_plumbing", true, 3));
    }

    @Test
    void creerNettoieEtJournalise() {
        int id = service.create(1, "  Jardinage ", "", " ", null);
        assertEquals("Jardinage", store.get(id).nameFr());
        assertNull(store.get(id).nameAr());
        assertNull(store.get(id).description());
        assertEquals("CATEGORY_CREATED", audits.get(0).action());
    }

    @Test
    void nomFrancaisObligatoireEtBorne() {
        assertThrows(ValidationException.class, () -> service.create(1, "  ", null, null, null));
        assertThrows(ValidationException.class, () -> service.create(1, "x".repeat(61), null, null, null));
        assertThrows(ValidationException.class, () -> service.create(1, "Ok", null, "d".repeat(256), null));
        assertThrows(ValidationException.class, () -> service.create(1, "Ok", null, null, "i".repeat(41)));
    }

    @Test
    void nomEnDoublonRefuseSansVerifierLaCasse() {
        assertThrows(BusinessRuleException.class, () -> service.create(1, "plomberie", null, null, null));
        assertEquals(1, store.size());
    }

    @Test
    void modifierGardeSonPropreNomMaisPasCeluiDUneAutre() {
        service.create(1, "Jardinage", null, null, null);
        service.update(1, 1, "Plomberie", "سباكة", "nouvelle description", null);
        assertEquals("nouvelle description", store.get(1).description());
        assertThrows(BusinessRuleException.class, () -> service.update(1, 1, "Jardinage", null, null, null));
        assertThrows(NotFoundException.class, () -> service.update(1, 99, "Autre", null, null, null));
    }

    @Test
    void desactiverPuisReactiver() {
        service.setActive(1, 1, false);
        assertFalse(store.get(1).active());
        assertThrows(BusinessRuleException.class, () -> service.setActive(1, 1, false));
        service.setActive(1, 1, true);
        assertTrue(store.get(1).active());
        assertEquals("CATEGORY_DEACTIVATED", audits.get(0).action());
        assertEquals("CATEGORY_ACTIVATED", audits.get(1).action());
    }
}
