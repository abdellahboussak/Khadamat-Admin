/*
 * Projet : KHADAMAT
 * Fichier : RiskScoreServiceTest.java
 * Description : Tests unitaires du score de risque (poids, donnees insuffisantes, bornes, niveaux)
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
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.model.VerificationStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskScoreServiceTest {

    @Test
    void professionnelSansHistoriqueNeCoteRien() {
        assertEquals(0, RiskScoreService.score(stats(0.0, 0, 0, 0, 0, 0, 0)));
    }

    @Test
    void uneSeuleAnnulationOuUneSeuleMauvaiseNoteNePunitPas() {
        assertEquals(0, RiskScoreService.score(stats(1.0, 1, 0, 1, 1, 0, 0)));
        assertEquals(0, RiskScoreService.score(stats(1.0, 2, 0, 2, 2, 0, 0)));
    }

    @Test
    void annulationsCinquanteCentDonnentQuarantePoints() {
        assertEquals(40, RiskScoreService.score(stats(5.0, 0, 0, 10, 5, 0, 0)));
        assertEquals(16, RiskScoreService.score(stats(5.0, 0, 0, 10, 2, 0, 0))); // 20 % annulees = 40 % des points
    }

    @Test
    void annulationsPlafonneesMemeAvecDonneesIncoherentes() {
        assertEquals(40, RiskScoreService.score(stats(5.0, 0, 0, 4, 9, 0, 0)));
    }

    @Test
    void noteSousQuatreCommenceAPunir() {
        assertEquals(0, RiskScoreService.score(stats(4.0, 5, 0, 0, 0, 0, 0)));
        assertEquals(15, RiskScoreService.score(stats(3.0, 5, 0, 0, 0, 0, 0)));
        assertEquals(30, RiskScoreService.score(stats(2.0, 5, 0, 0, 0, 0, 0)));
        assertEquals(30, RiskScoreService.score(stats(0.5, 5, 0, 0, 0, 0, 0)));
        assertEquals(0, RiskScoreService.score(stats(5.0, 5, 0, 0, 0, 0, 0)));
    }

    @Test
    void signalementsEtEchecsDeConnexion() {
        assertEquals(25, RiskScoreService.score(stats(0.0, 0, 0, 0, 0, 3, 0)));
        assertEquals(25, RiskScoreService.score(stats(0.0, 0, 0, 0, 0, 10, 0)));
        assertEquals(5, RiskScoreService.score(stats(0.0, 0, 0, 0, 0, 0, 3)));
        assertEquals(8, RiskScoreService.score(stats(0.0, 0, 0, 0, 0, 1, 0)));
    }

    @Test
    void pireCasFaitCent() {
        assertEquals(100, RiskScoreService.score(stats(1.0, 10, 0, 10, 10, 5, 5)));
    }

    @Test
    void niveauxEtLeursBornes() {
        assertEquals(RiskLevel.LOW, RiskScoreService.level(0));
        assertEquals(RiskLevel.LOW, RiskScoreService.level(24));
        assertEquals(RiskLevel.MEDIUM, RiskScoreService.level(25));
        assertEquals(RiskLevel.MEDIUM, RiskScoreService.level(49));
        assertEquals(RiskLevel.HIGH, RiskScoreService.level(50));
        assertEquals(RiskLevel.HIGH, RiskScoreService.level(100));
    }

    @Test
    void listeTrieeParScoreDecroissantEtFiltrable() {
        ProfessionalStatsDao dao = () -> List.of(
                named("Calme", stats(5.0, 10, 20, 10, 0, 0, 0)),
                named("Risque", stats(1.5, 10, 2, 10, 8, 3, 0)),
                named("Moyen", stats(5.0, 0, 0, 10, 5, 0, 0)));
        RiskScoreService service = new RiskScoreService(dao);

        List<ProfessionalRisk> all = service.list(null);
        assertEquals(List.of("Risque", "Moyen", "Calme"), all.stream().map(r -> r.stats().fullName()).toList());
        assertEquals(RiskLevel.HIGH, all.get(0).level());
        assertEquals(1, service.list(RiskLevel.HIGH).size());
        assertEquals("Calme", service.list(RiskLevel.LOW).get(0).stats().fullName());
    }

    @Test
    void aScoreEgalOrdreAlphabetique() {
        ProfessionalStatsDao dao = () -> List.of(named("Zineb", stats(5.0, 0, 0, 0, 0, 0, 0)),
                named("Amine", stats(5.0, 0, 0, 0, 0, 0, 0)));
        assertEquals("Amine", new RiskScoreService(dao).list(null).get(0).stats().fullName());
    }

    private static ProfessionalStats named(String name, ProfessionalStats s) {
        return new ProfessionalStats(s.professionalId(), name, "Activité", "Casablanca", s.verificationStatus(),
                s.accountStatus(), s.ratingAvg(), s.ratingCount(), s.completedCount(), s.totalBookings(),
                s.cancelledByProfessional(), s.openReports(), s.failedLoginAttempts());
    }

    /** ratingAvg, ratingCount, completed, totalBookings, cancelledByPro, openReports, failedLogins */
    private static ProfessionalStats stats(double rating, int ratingCount, int completed, int total, int cancelled,
                                           int reports, int failures) {
        return new ProfessionalStats(1, "Pro", "Activité", "Casablanca", VerificationStatus.VERIFIED,
                UserStatus.ACTIVE, rating, ratingCount, completed, total, cancelled, reports, failures);
    }
}
