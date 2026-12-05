/*
 * Projet : KHADAMAT
 * Fichier : StatCard.java
 * Description : Carte de statistique : bandeau de couleur, grand nombre et libelle
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public class StatCard extends JPanel {

    private final Color accent;
    private final JLabel valueLabel = new JLabel("-");

    public StatCard(String caption, Color accent) {
        this.accent = accent;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 22, 10, 16));
        valueLabel.setFont(Theme.font(java.awt.Font.BOLD, 28));
        valueLabel.setForeground(Theme.TEXT);
        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(Theme.SMALL);
        captionLabel.setForeground(Theme.TEXT_MUTED);
        add(valueLabel);
        add(captionLabel);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.CARD_BACKGROUND);
        g.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1.0, getHeight() - 1.0, 14, 14));
        g.setColor(Theme.BORDER);
        g.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1.0, getHeight() - 1.0, 14, 14));
        g.setColor(accent);
        g.fill(new RoundRectangle2D.Double(0, 14, 5, getHeight() - 28.0, 5, 5));
        g.dispose();
        super.paintComponent(graphics);
    }
}
