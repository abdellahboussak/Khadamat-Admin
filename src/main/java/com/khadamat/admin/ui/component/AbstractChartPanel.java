/*
 * Projet : KHADAMAT
 * Fichier : AbstractChartPanel.java
 * Description : Base des graphiques dessines avec Graphics2D : carte blanche, titre, message si aucune donnee
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.util.Messages;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public abstract class AbstractChartPanel extends JPanel {

    private final String title;

    protected AbstractChartPanel(String title) {
        this.title = title;
        setOpaque(false);
        setPreferredSize(new Dimension(420, 225));
    }

    protected abstract boolean isEmpty();

    /** Dessine le graphique dans la zone plot (marges et titre deja reserves). */
    protected abstract void paintChart(Graphics2D g, Rectangle plot);

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Theme.CARD_BACKGROUND);
        g.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1.0, getHeight() - 1.0, 14, 14));
        g.setColor(Theme.BORDER);
        g.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1.0, getHeight() - 1.0, 14, 14));

        g.setFont(Theme.font(java.awt.Font.BOLD, 15));
        g.setColor(Theme.TEXT);
        g.drawString(title, 20, 30);

        Rectangle plot = new Rectangle(46, 50, Math.max(10, getWidth() - 46 - 24), Math.max(10, getHeight() - 50 - 40));
        if (isEmpty()) {
            g.setFont(Theme.BODY);
            g.setColor(Theme.TEXT_MUTED);
            String message = Messages.get("chart.empty");
            FontMetrics fm = g.getFontMetrics();
            g.drawString(message, (getWidth() - fm.stringWidth(message)) / 2, getHeight() / 2);
        } else {
            paintChart(g, plot);
        }
        g.dispose();
    }

    /**
     * Pas de l'axe vertical : 4 graduations entieres et "rondes" qui couvrent max
     * (ex. max 41 -> pas 15, axe 0-15-30-45-60 ; max 12 -> pas 3, axe 0-3-6-9-12).
     */
    protected static int axisStep(int max) {
        int step = (int) Math.ceil(Math.max(max, 1) / 4.0);
        if (step < 10) {
            return step;
        }
        int unit = (int) Math.pow(10, Math.floor(Math.log10(step))) / 2; // 10 -> 5, 100 -> 50
        return (int) (Math.ceil(step / (double) unit) * unit);
    }

    /** Coupe le texte avec des points de suspension pour qu'il tienne dans maxWidth. */
    protected static String fit(FontMetrics fm, String text, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String cut = text;
        while (cut.length() > 1 && fm.stringWidth(cut + "...") > maxWidth) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "...";
    }
}
