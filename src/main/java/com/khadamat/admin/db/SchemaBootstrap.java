/*
 * Projet : KHADAMAT
 * Fichier : SchemaBootstrap.java
 * Description : Creation de la seule table ajoutee par l'application de bureau : admin_audit_log
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.db;

/** Les tables existantes (Flyway V1-V3) ne sont jamais modifiees ; Flyway ignore les tables inconnues. */
public class SchemaBootstrap {

    static final String CREATE_AUDIT_LOG = """
            CREATE TABLE IF NOT EXISTS admin_audit_log (
              id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
              admin_id BIGINT UNSIGNED NOT NULL,
              action VARCHAR(40) NOT NULL,
              target_type VARCHAR(30) NOT NULL,
              target_id BIGINT UNSIGNED NULL,
              details VARCHAR(500) NULL,
              created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              CONSTRAINT fk_audit_admin FOREIGN KEY (admin_id) REFERENCES users(id) ON DELETE RESTRICT,
              KEY idx_audit_created (created_at),
              KEY idx_audit_admin (admin_id, created_at)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """;

    private final Database database;

    public SchemaBootstrap(Database database) {
        this.database = database;
    }

    public void ensure() {
        database.update(CREATE_AUDIT_LOG, Database.NO_PARAMS);
    }
}
