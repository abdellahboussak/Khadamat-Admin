/*
 * Projet : KHADAMAT
 * Fichier : RiskScoreService.java
 * Description : Score de risque des professionnels (0 a 100) : annulations, notes, signalements, echecs de connexion
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.ProfessionalStatsDao;
import com.khadamat.admin.model.ProfessionalRisk;
import com.khadamat.admin.model.ProfessionalStats;
import com.khadamat.admin.model.RiskLevel;

import java.util.Comparator;
import java.util.List;

/**
 * Points de risque (plus c'est haut, plus il faut surveiller) :
 * annulations par le professionnel 40, note moyenne faible 30, signalements non clos 25, echecs de connexion 5.
 * Une composante vaut 0 tant que les donnees sont insuffisantes (moins de 3 reservations ou 3 avis) :
 * un nouveau professionnel n'est pas puni pour une seule annulation ou une seule mauvaise note.
 */
public class RiskScoreService {

    static final int W_CANCELLATION = 40;
    static final int W_RATING = 30;
    static final int W_REPORTS = 25;
    static final int W_LOGIN = 5;

    static final int MIN_BOOKINGS = 3;
    static final int MIN_REVIEWS = 3;
    /** 50 % d'annulations par le professionnel donnent tous les points d'annulation. */
    static final double FULL_CANCELLATION_RATE = 0.5;
    /** Note >= 4,0 : aucun point ; note <= 2,0 : tous les points. */
    static final double GOOD_RATING = 4.0;
    static final double BAD_RATING = 2.0;
    static final int REPORTS_FOR_FULL_POINTS = 3;
    static final int FAILURES_FOR_FULL_POINTS = 3;

    static final int MEDIUM_FROM = 25;
    static final int HIGH_FROM = 50;

    private final ProfessionalStatsDao dao;

    public RiskScoreService(ProfessionalStatsDao dao) {
        this.dao = dao;
    }

    /** @param filter null = tous les niveaux ; les plus risques d'abord */
    public List<ProfessionalRisk> list(RiskLevel filter) {
        return dao.findAll().stream()
                .map(s -> {
                    int score = score(s);
                    return new ProfessionalRisk(s, score, level(score));
                })
                .filter(r -> filter == null || r.level() == filter)
                .sorted(Comparator.comparingInt(ProfessionalRisk::score).reversed()
                        .thenComparing(r -> r.stats().fullName()))
                .toList();
    }

    public static int score(ProfessionalStats s) {
        double cancellation = 0;
        if (s.totalBookings() >= MIN_BOOKINGS) {
            double rate = s.cancelledByProfessional() / (double) s.totalBookings();
            cancellation = W_CANCELLATION * Math.min(1.0, rate / FULL_CANCELLATION_RATE);
        }
        double rating = 0;
        if (s.ratingCount() >= MIN_REVIEWS) {
            double gap = (GOOD_RATING - s.ratingAvg()) / (GOOD_RATING - BAD_RATING);
            rating = W_RATING * Math.max(0.0, Math.min(1.0, gap));
        }
        double reports = W_REPORTS * Math.min(1.0, s.openReports() / (double) REPORTS_FOR_FULL_POINTS);
        double login = W_LOGIN * Math.min(1.0, s.failedLoginAttempts() / (double) FAILURES_FOR_FULL_POINTS);
        return (int) Math.round(cancellation + rating + reports + login);
    }

    public static RiskLevel level(int score) {
        if (score >= HIGH_FROM) {
            return RiskLevel.HIGH;
        }
        return score >= MEDIUM_FROM ? RiskLevel.MEDIUM : RiskLevel.LOW;
    }
}
