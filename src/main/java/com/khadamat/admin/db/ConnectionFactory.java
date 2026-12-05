/*
 * Projet : KHADAMAT
 * Fichier : ConnectionFactory.java
 * Description : Ouverture des connexions JDBC vers le schema MySQL khadamat
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.db;

import com.khadamat.admin.config.AppConfig;
import com.khadamat.admin.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    static final String DEFAULT_PARAMS =
            "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";

    private final String url;
    private final String user;
    private final String password;

    public ConnectionFactory(AppConfig config) {
        this.url = withParams(config.url());
        this.user = config.user();
        this.password = config.password();
    }

    /** Ajoute les parametres usuels uniquement si l'URL n'en contient pas deja. */
    static String withParams(String url) {
        return url.contains("?") ? url : url + "?" + DEFAULT_PARAMS;
    }

    public Connection open() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("Connexion à MySQL impossible. Vérifiez que le serveur est démarré "
                    + "et que db.properties est correct.", e);
        }
    }
}
