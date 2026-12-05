/*
 * Projet : KHADAMAT
 * Fichier : MainFrame.java
 * Description : Fenetre principale : encadre MainView
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui;

import com.khadamat.admin.model.User;
import com.khadamat.admin.service.AppServices;
import com.khadamat.admin.util.Messages;

import javax.swing.JFrame;

public class MainFrame extends JFrame {

    public MainFrame(User admin, AppServices services, Runnable onLogout) {
        super(Messages.get("app.title"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new MainView(admin, services, () -> {
            dispose();
            onLogout.run();
        }));
        setSize(1360, 820);
        setMinimumSize(new java.awt.Dimension(1100, 680));
        setLocationRelativeTo(null);
    }
}
