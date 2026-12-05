/*
 * Projet : KHADAMAT
 * Fichier : Main.java
 * Description : Point d'entree : configuration, creation du schema d'audit, connexion puis fenetre principale
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin;

import com.khadamat.admin.config.AppConfig;
import com.khadamat.admin.dao.jdbc.AuditJdbcDao;
import com.khadamat.admin.dao.jdbc.BookingJdbcDao;
import com.khadamat.admin.dao.jdbc.CategoryJdbcDao;
import com.khadamat.admin.dao.jdbc.MessageJdbcDao;
import com.khadamat.admin.dao.jdbc.NotificationJdbcDao;
import com.khadamat.admin.dao.jdbc.ProfessionalJdbcDao;
import com.khadamat.admin.dao.jdbc.ProfessionalStatsJdbcDao;
import com.khadamat.admin.dao.jdbc.ReportJdbcDao;
import com.khadamat.admin.dao.jdbc.StatsJdbcDao;
import com.khadamat.admin.dao.jdbc.UserAdminJdbcDao;
import com.khadamat.admin.dao.jdbc.UserJdbcDao;
import com.khadamat.admin.dao.jdbc.VerificationDocumentJdbcDao;
import com.khadamat.admin.db.ConnectionFactory;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.db.SchemaBootstrap;
import com.khadamat.admin.security.BCryptPasswordChecker;
import com.khadamat.admin.security.CinCrypto;
import com.khadamat.admin.service.AppServices;
import com.khadamat.admin.service.AuditLogService;
import com.khadamat.admin.service.AuditService;
import com.khadamat.admin.service.AuthService;
import com.khadamat.admin.service.BookingService;
import com.khadamat.admin.service.CategoryService;
import com.khadamat.admin.service.ReportService;
import com.khadamat.admin.service.RiskScoreService;
import com.khadamat.admin.service.StatsService;
import com.khadamat.admin.service.UserAdminService;
import com.khadamat.admin.service.VerificationService;
import com.khadamat.admin.ui.LoginFrame;
import com.khadamat.admin.ui.MainFrame;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.ErrorMessages;
import com.khadamat.admin.util.Messages;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.time.Clock;

public final class Main {

    private static AuthService authService;
    private static AppServices appServices;

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        Theme.install();
        try {
            AppConfig config = AppConfig.load();
            Database database = new Database(new ConnectionFactory(config));
            Clock clock = Clock.systemDefaultZone();
            UserJdbcDao userDao = new UserJdbcDao(database);
            AuditJdbcDao auditJdbc = new AuditJdbcDao(database);
            AuditService audit = new AuditService(auditJdbc, clock);
            authService = new AuthService(userDao, new BCryptPasswordChecker(), audit, clock);
            CinCrypto cinCrypto = config.hasCinKey() ? new CinCrypto(config.cinKey()) : null;
            BookingJdbcDao bookingDao = new BookingJdbcDao(database);
            appServices = new AppServices(
                    new VerificationService(new ProfessionalJdbcDao(database),
                            new VerificationDocumentJdbcDao(database), new NotificationJdbcDao(database),
                            cinCrypto, audit, database, clock),
                    new UserAdminService(new UserAdminJdbcDao(database), userDao, audit, database, clock),
                    new ReportService(new ReportJdbcDao(database), bookingDao, new MessageJdbcDao(database), audit,
                            database, clock),
                    new BookingService(bookingDao),
                    new CategoryService(new CategoryJdbcDao(database), audit, database),
                    new StatsService(new StatsJdbcDao(database), clock),
                    new RiskScoreService(new ProfessionalStatsJdbcDao(database)),
                    new AuditLogService(auditJdbc));
            Async.run(() -> {
                new SchemaBootstrap(database).ensure();
                return Boolean.TRUE;
            }, ok -> showLogin(), Main::fatal);
        } catch (RuntimeException e) {
            fatal(e);
        }
    }

    private static void showLogin() {
        new LoginFrame(authService, user -> new MainFrame(user, appServices, Main::showLogin).setVisible(true)).setVisible(true);
    }

    private static void fatal(Throwable error) {
        JOptionPane.showMessageDialog(null, ErrorMessages.of(error), Messages.get("app.title"),
                JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }
}
