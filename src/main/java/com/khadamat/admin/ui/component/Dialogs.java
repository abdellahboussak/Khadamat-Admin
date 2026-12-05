/*
 * Projet : KHADAMAT
 * Fichier : Dialogs.java
 * Description : Boites de dialogue communes (erreur, confirmation, saisie)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.util.ErrorMessages;
import com.khadamat.admin.util.Messages;

import javax.swing.JOptionPane;
import java.awt.Component;

public final class Dialogs {

    private Dialogs() {
    }

    public static void error(Component parent, Throwable error) {
        JOptionPane.showMessageDialog(parent, ErrorMessages.of(error), Messages.get("app.title"),
                JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, Messages.get("app.title"),
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** @return le texte saisi, ou null si l'administrateur annule */
    public static String ask(Component parent, String message) {
        return JOptionPane.showInputDialog(parent, message, Messages.get("app.title"), JOptionPane.QUESTION_MESSAGE);
    }
}
