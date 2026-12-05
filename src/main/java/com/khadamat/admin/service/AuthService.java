/*
 * Projet : KHADAMAT
 * Fichier : AuthService.java
 * Description : Connexion de l'administrateur : memes regles que le backend (BCrypt, 5 echecs = verrou 15 min)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.UserDao;
import com.khadamat.admin.exception.AuthException;
import com.khadamat.admin.exception.DataAccessException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.User;
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.security.PasswordChecker;
import com.khadamat.admin.util.Validators;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;

public class AuthService {

    static final int MAX_FAILED_ATTEMPTS = 5;
    static final int LOCK_MINUTES = 15;

    private static final System.Logger LOG = System.getLogger(AuthService.class.getName());

    private final UserDao users;
    private final PasswordChecker passwordChecker;
    private final AuditService audit;
    private final Clock clock;

    public AuthService(UserDao users, PasswordChecker passwordChecker, AuditService audit, Clock clock) {
        this.users = users;
        this.passwordChecker = passwordChecker;
        this.audit = audit;
        this.clock = clock;
    }

    /**
     * @throws ValidationException saisie vide ou e-mail mal forme
     * @throws AuthException       identifiants faux, compte verrouille/suspendu ou role different de ADMIN
     */
    public User login(String email, String password) {
        String cleanEmail = Validators.requireNotBlank("L'e-mail", email).toLowerCase(Locale.ROOT);
        if (!Validators.isEmail(cleanEmail)) {
            throw new ValidationException("Adresse e-mail invalide.");
        }
        if (Validators.isBlank(password)) {
            throw new ValidationException("Le mot de passe est obligatoire.");
        }

        User user = users.findByEmail(cleanEmail).orElseThrow(AuthService::invalidCredentials);
        LocalDateTime now = LocalDateTime.now(clock);

        if (user.lockedUntil() != null && user.lockedUntil().isAfter(now)) {
            throw new AuthException("Trop de tentatives. Compte verrouillé, réessayez dans quelques minutes.");
        }
        if (!passwordChecker.matches(password, user.passwordHash())) {
            registerFailure(user, now);
            throw invalidCredentials();
        }
        if (user.status() == UserStatus.SUSPENDED) {
            throw new AuthException("Ce compte est suspendu.");
        }
        if (user.status() == UserStatus.DELETED) {
            throw invalidCredentials();
        }
        if (user.role() != Role.ADMIN) {
            throw new AuthException("Accès réservé aux administrateurs.");
        }

        users.updateLoginState(user.id(), 0, null);
        try {
            audit.log(user.id(), "LOGIN", "USER", user.id(), null);
        } catch (DataAccessException e) {
            LOG.log(System.Logger.Level.WARNING, "Journal d'audit indisponible", e); // ne bloque pas la connexion
        }
        return user;
    }

    private void registerFailure(User user, LocalDateTime now) {
        int attempts = user.failedLoginAttempts() + 1;
        LocalDateTime lockedUntil = user.lockedUntil();
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            lockedUntil = now.plusMinutes(LOCK_MINUTES);
            attempts = 0;
        }
        users.updateLoginState(user.id(), attempts, lockedUntil);
    }

    private static AuthException invalidCredentials() {
        return new AuthException("E-mail ou mot de passe incorrect.");
    }
}
