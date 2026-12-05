/*
 * Projet : KHADAMAT
 * Fichier : AppServices.java
 * Description : Regroupe les services partages par les ecrans de l'application
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

public record AppServices(VerificationService verification, UserAdminService users, ReportService reports,
                          BookingService bookings, CategoryService categories, StatsService stats,
                          RiskScoreService risks, AuditLogService auditLog) {
}
