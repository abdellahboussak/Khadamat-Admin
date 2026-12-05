/*
 * Projet : KHADAMAT
 * Fichier : AuthServiceTest.java
 * Description : Tests unitaires de la connexion administrateur avec un faux UserDao en memoire
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.AuditDao;
import com.khadamat.admin.dao.UserDao;
import com.khadamat.admin.exception.AuthException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.AuditEntry;
import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.User;
import com.khadamat.admin.model.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 5, 10, 0);

    private final Map<String, User> byEmail = new HashMap<>();
    private final List<AuditEntry> audits = new ArrayList<>();
    private AuthService service;

    @BeforeEach
    void setUp() {
        UserDao dao = new UserDao() {
            @Override
            public Optional<User> findByEmail(String email) {
                return Optional.ofNullable(byEmail.get(email));
            }

            @Override
            public void updateLoginState(long userId, int failedAttempts, LocalDateTime lockedUntil) {
                byEmail.replaceAll((k, u) -> u.id() != userId ? u : new User(u.id(), u.role(), u.firstName(),
                        u.lastName(), u.email(), u.phone(), u.passwordHash(), u.status(), failedAttempts, lockedUntil));
            }
        };
        AuditDao auditDao = entry -> {
            audits.add(entry);
            return audits.size();
        };
        service = new AuthService(dao, (raw, hash) -> hash.equals("hash:" + raw),
                new AuditService(auditDao, CLOCK), CLOCK);
        put(user("admin@khadamat.ma", Role.ADMIN, UserStatus.ACTIVE, 0, null));
    }

    @Test
    void connexionReussieReinitialiseLesEchecsEtJournalise() {
        put(user("admin@khadamat.ma", Role.ADMIN, UserStatus.ACTIVE, 3, null));
        User user = service.login("  Admin@Khadamat.ma ", "secret");
        assertEquals(1L, user.id());
        assertEquals(0, byEmail.get("admin@khadamat.ma").failedLoginAttempts());
        assertEquals("LOGIN", audits.get(0).action());
    }

    @Test
    void mauvaisMotDePasseIncrementeLeCompteur() {
        assertThrows(AuthException.class, () -> service.login("admin@khadamat.ma", "faux"));
        assertEquals(1, byEmail.get("admin@khadamat.ma").failedLoginAttempts());
    }

    @Test
    void cinquiemeEchecVerrouilleQuinzeMinutes() {
        put(user("admin@khadamat.ma", Role.ADMIN, UserStatus.ACTIVE, 4, null));
        assertThrows(AuthException.class, () -> service.login("admin@khadamat.ma", "faux"));
        User after = byEmail.get("admin@khadamat.ma");
        assertEquals(0, after.failedLoginAttempts());
        assertEquals(NOW.plusMinutes(15), after.lockedUntil());
    }

    @Test
    void compteVerrouilleRefuseMemeAvecBonMotDePasse() {
        put(user("admin@khadamat.ma", Role.ADMIN, UserStatus.ACTIVE, 0, NOW.plusMinutes(5)));
        AuthException e = assertThrows(AuthException.class, () -> service.login("admin@khadamat.ma", "secret"));
        assertEquals("Trop de tentatives. Compte verrouillé, réessayez dans quelques minutes.", e.getMessage());
    }

    @Test
    void verrouExpirePermetLaConnexion() {
        put(user("admin@khadamat.ma", Role.ADMIN, UserStatus.ACTIVE, 0, NOW.minusMinutes(1)));
        assertEquals(1L, service.login("admin@khadamat.ma", "secret").id());
        assertNull(byEmail.get("admin@khadamat.ma").lockedUntil());
    }

    @Test
    void compteSuspenduRefuse() {
        put(user("admin@khadamat.ma", Role.ADMIN, UserStatus.SUSPENDED, 0, null));
        AuthException e = assertThrows(AuthException.class, () -> service.login("admin@khadamat.ma", "secret"));
        assertEquals("Ce compte est suspendu.", e.getMessage());
    }

    @Test
    void clientOuProfessionnelRefuse() {
        put(user("client@khadamat.ma", Role.CLIENT, UserStatus.ACTIVE, 0, null));
        AuthException e = assertThrows(AuthException.class, () -> service.login("client@khadamat.ma", "secret"));
        assertEquals("Accès réservé aux administrateurs.", e.getMessage());
    }

    @Test
    void emailInconnuMemeMessageQueMauvaisMotDePasse() {
        AuthException unknown = assertThrows(AuthException.class, () -> service.login("nobody@khadamat.ma", "secret"));
        AuthException wrong = assertThrows(AuthException.class, () -> service.login("admin@khadamat.ma", "faux"));
        assertEquals(wrong.getMessage(), unknown.getMessage());
    }

    @Test
    void saisieInvalide() {
        assertThrows(ValidationException.class, () -> service.login("", "secret"));
        assertThrows(ValidationException.class, () -> service.login("pas-un-email", "secret"));
        assertThrows(ValidationException.class, () -> service.login("admin@khadamat.ma", "  "));
    }

    private void put(User u) {
        byEmail.put(u.email(), u);
    }

    private static User user(String email, Role role, UserStatus status, int failed, LocalDateTime lockedUntil) {
        long id = role == Role.ADMIN ? 1L : 2L;
        return new User(id, role, "Karim", "Admin", email, "0600000001", "hash:secret", status, failed, lockedUntil);
    }
}
