/*
 * Projet : KHADAMAT
 * Fichier : UserAdminService.java
 * Description : Gestion des comptes par l'administrateur : recherche, suspension, reactivation, deverrouillage
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.UserAdminDao;
import com.khadamat.admin.dao.UserDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.exception.BusinessRuleException;
import com.khadamat.admin.exception.NotFoundException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.model.UserSummary;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class UserAdminService {

    static final int MAX_SEARCH_LENGTH = 100;

    private final UserAdminDao dao;
    private final UserDao userDao;
    private final AuditService audit;
    private final TransactionRunner tx;
    private final Clock clock;

    public UserAdminService(UserAdminDao dao, UserDao userDao, AuditService audit, TransactionRunner tx, Clock clock) {
        this.dao = dao;
        this.userDao = userDao;
        this.audit = audit;
        this.tx = tx;
        this.clock = clock;
    }

    public List<UserSummary> search(String text, Role role, UserStatus status) {
        String clean = text == null ? "" : text.trim();
        if (clean.length() > MAX_SEARCH_LENGTH) {
            throw new ValidationException("La recherche ne doit pas dépasser " + MAX_SEARCH_LENGTH + " caractères.");
        }
        return dao.search(clean, role, status);
    }

    /** Suspend un compte actif et coupe ses sessions ouvertes (refresh tokens). */
    public void suspend(long adminId, long userId) {
        UserSummary user = load(userId);
        if (user.id() == adminId) {
            throw new BusinessRuleException("Vous ne pouvez pas suspendre votre propre compte.");
        }
        if (user.role() == Role.ADMIN) {
            throw new BusinessRuleException("Un compte administrateur ne peut pas être suspendu ici.");
        }
        if (user.status() != UserStatus.ACTIVE) {
            throw new BusinessRuleException("Seul un compte actif peut être suspendu.");
        }
        tx.inTransaction(() -> {
            dao.updateStatus(userId, UserStatus.SUSPENDED);
            dao.revokeRefreshTokens(userId);
            audit.log(adminId, "USER_SUSPENDED", "USER", userId, user.fullName());
        });
    }

    public void reactivate(long adminId, long userId) {
        UserSummary user = load(userId);
        if (user.status() != UserStatus.SUSPENDED) {
            throw new BusinessRuleException("Seul un compte suspendu peut être réactivé.");
        }
        tx.inTransaction(() -> {
            dao.updateStatus(userId, UserStatus.ACTIVE);
            audit.log(adminId, "USER_REACTIVATED", "USER", userId, user.fullName());
        });
    }

    /** Remet a zero les echecs de connexion et leve le verrou de 15 minutes. */
    public void unlock(long adminId, long userId) {
        UserSummary user = load(userId);
        boolean locked = user.lockedUntil() != null && user.lockedUntil().isAfter(LocalDateTime.now(clock));
        if (!locked && user.failedLoginAttempts() == 0) {
            throw new BusinessRuleException("Ce compte n'est pas verrouillé.");
        }
        tx.inTransaction(() -> {
            userDao.updateLoginState(userId, 0, null);
            audit.log(adminId, "USER_UNLOCKED", "USER", userId, user.fullName());
        });
    }

    private UserSummary load(long userId) {
        return dao.findById(userId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
    }
}
