/*
 * Projet : KHADAMAT
 * Fichier : NavButton.java
 * Description : Bouton du menu lateral : texte large, survol, element actif en bleu avec barre d'accent
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JToggleButton;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public class NavButton extends JToggleButton {

    public NavButton(String text) {
        super(text);
        setFont(Theme.font(java.awt.Font.PLAIN, 16));
        setForeground(Theme.SIDEBAR_TEXT);
        setHorizontalAlignment(LEFT);
        setBorder(BorderFactory.createEmptyBorder(0, 26, 0, 12));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(240, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        addChangeListener(e -> setFont(Theme.font(isSelected() ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 16)));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (isSelected() || getModel().isRollover()) {
            g.setColor(isSelected() ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_HOVER);
            g.fill(new RoundRectangle2D.Double(10, 2, getWidth() - 20.0, getHeight() - 4.0, 12, 12));
        }
        if (isSelected()) {
            g.setColor(java.awt.Color.WHITE);
            g.fill(new RoundRectangle2D.Double(10, 12, 4, getHeight() - 24.0, 4, 4));
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}
