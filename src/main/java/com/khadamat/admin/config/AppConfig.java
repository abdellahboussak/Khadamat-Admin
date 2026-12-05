/*
 * Projet : KHADAMAT
 * Fichier : AppConfig.java
 * Description : Chargement de la configuration locale (db.properties) : URL MySQL, utilisateur, mot de passe, cle CIN
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.config;

import com.khadamat.admin.exception.ConfigException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Le fichier db.properties n'est jamais versionne : il contient le mot de passe MySQL et, optionnellement,
 * la phrase secrete CIN_ENCRYPTION_KEY du backend (sans elle, les CIN restent masquees).
 */
public record AppConfig(String url, String user, String password, String cinKey) {

    public static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/khadamat";
    public static final String DEFAULT_FILE = "db.properties";

    /** Fichier indique par -Dkhadamat.config=..., sinon db.properties dans le dossier courant. */
    public static AppConfig load() {
        Path path = Path.of(System.getProperty("khadamat.config", DEFAULT_FILE));
        if (!Files.isRegularFile(path)) {
            throw new ConfigException("Fichier « " + path.toAbsolutePath() + " » introuvable. "
                    + "Copiez db.properties.example en db.properties puis renseignez le mot de passe MySQL.");
        }
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            throw new ConfigException("Lecture de " + path + " impossible.", e);
        }
        return fromProperties(props);
    }

    public static AppConfig fromProperties(Properties props) {
        String url = props.getProperty("db.url", DEFAULT_URL).trim();
        String user = props.getProperty("db.user", "").trim();
        if (url.isEmpty() || user.isEmpty()) {
            throw new ConfigException("db.url et db.user sont obligatoires dans db.properties.");
        }
        return new AppConfig(url, user, props.getProperty("db.password", ""),
                props.getProperty("security.cin-key", "").trim());
    }

    public boolean hasCinKey() {
        return cinKey != null && cinKey.length() >= 16;
    }
}
