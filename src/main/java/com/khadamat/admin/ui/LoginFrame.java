/*
 * Projet : KHADAMAT
 * Fichier : LoginFrame.java
 * Description : Fenetre de connexion de l'administrateur
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui;

import com.khadamat.admin.model.User;
import com.khadamat.admin.service.AuthService;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.ErrorMessages;
import com.khadamat.admin.util.Messages;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public class LoginFrame extends JFrame {

    private final JTextField emailField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final JButton loginButton = new JButton(Messages.get("login.button"));
    private final JLabel errorLabel = new JLabel(" ");

    public LoginFrame(AuthService auth, Consumer<User> onLoggedIn) {
        super(Messages.get("app.title"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(32, 40, 32, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);

        JLabel title = new JLabel(Messages.get("login.title"));
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.PRIMARY);
        form.add(title, c);
        form.add(new JLabel(Messages.get("login.subtitle")), c);
        c.insets = new Insets(16, 0, 2, 0);
        form.add(new JLabel(Messages.get("login.email")), c);
        c.insets = new Insets(2, 0, 2, 0);
        form.add(emailField, c);
        c.insets = new Insets(10, 0, 2, 0);
        form.add(new JLabel(Messages.get("login.password")), c);
        c.insets = new Insets(2, 0, 2, 0);
        form.add(passwordField, c);
        errorLabel.setForeground(Theme.ERROR);
        c.insets = new Insets(10, 0, 4, 0);
        form.add(errorLabel, c);
        loginButton.setBackground(Theme.PRIMARY);
        loginButton.setForeground(java.awt.Color.WHITE);
        form.add(loginButton, c);

        setContentPane(form);
        getRootPane().setDefaultButton(loginButton);
        loginButton.addActionListener(e -> submit(auth, onLoggedIn));
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void submit(AuthService auth, Consumer<User> onLoggedIn) {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        errorLabel.setText(" ");
        loginButton.setEnabled(false);
        Async.run(() -> auth.login(email, password), user -> {
            dispose();
            onLoggedIn.accept(user);
        }, error -> {
            errorLabel.setText("<html>" + ErrorMessages.of(error) + "</html>");
            passwordField.setText("");
            loginButton.setEnabled(true);
            pack();
        });
    }
}
