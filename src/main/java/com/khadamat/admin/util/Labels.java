/*
 * Projet : KHADAMAT
 * Fichier : Labels.java
 * Description : Libelles francais des roles et statuts (depuis messages_fr.properties)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import com.khadamat.admin.model.BookingStatus;
import com.khadamat.admin.model.ReportKind;
import com.khadamat.admin.model.RiskLevel;
import com.khadamat.admin.model.ReportStatus;
import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.UserStatus;

public final class Labels {

    private Labels() {
    }

    public static String role(Role role) {
        return Messages.get("role." + role.name());
    }

    public static String status(UserStatus status) {
        return Messages.get("status." + status.name());
    }

    public static String reportStatus(ReportStatus status) {
        return Messages.get("rstatus." + status.name());
    }

    public static String reportKind(ReportKind kind) {
        return Messages.get("rkind." + kind.name());
    }

    public static String bookingStatus(BookingStatus status) {
        return Messages.get("bstatus." + status.name());
    }

    public static String risk(RiskLevel level) {
        return Messages.get("risk." + level.name());
    }
}
