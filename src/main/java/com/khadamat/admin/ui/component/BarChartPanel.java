/*
 * Projet : KHADAMAT
 * Fichier : BarChartPanel.java
 * Description : Graphique en barres verticales (reservations par statut, par categorie)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.model.LabelCount;
import com.khadamat.admin.ui.Theme;

import java.awt.BasicStroke;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class BarChartPanel extends AbstractChartPanel {

    private transient List<LabelCount> data = List.of();

    public BarChartPanel(String title) {
        super(title);
    }

    public void setData(List<LabelCount> newData) {
        this.data = List.copyOf(newData);
        repaint();
    }

    @Override
    protected boolean isEmpty() {
        return data.stream().mapToInt(LabelCount::count).sum() == 0;
    }

    @Override
    protected void paintChart(Graphics2D g, Rectangle plot) {
        int step = axisStep(data.stream().mapToInt(LabelCount::count).max().orElse(1));
        int max = step * 4;
        g.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i <= 4; i++) { // lignes de grille et valeurs de l'axe vertical
            int y = plot.y + plot.height - plot.height * i / 4;
            g.setColor(Theme.BORDER);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(plot.x, y, plot.x + plot.width, y);
            String label = String.valueOf(step * i);
            g.setColor(Theme.TEXT_MUTED);
            g.drawString(label, plot.x - 8 - fm.stringWidth(label), y + fm.getAscent() / 2 - 1);
        }
        int slot = plot.width / data.size();
        int barWidth = Math.max(8, Math.min(56, slot - 16));
        for (int i = 0; i < data.size(); i++) {
            LabelCount item = data.get(i);
            int height = (int) Math.round(plot.height * (item.count() / (double) max));
            int x = plot.x + i * slot + (slot - barWidth) / 2;
            int y = plot.y + plot.height - height;
            g.setColor(Theme.CHART_COLORS[i % Theme.CHART_COLORS.length]);
            if (height > 0) {
                g.fill(new RoundRectangle2D.Double(x, y, barWidth, height + 6.0, 8, 8));
                g.setColor(Theme.CARD_BACKGROUND); // masque l'arrondi du bas pour garder une base droite
                g.fillRect(x - 1, plot.y + plot.height, barWidth + 2, 8);
            }
            g.setColor(Theme.TEXT);
            String value = String.valueOf(item.count());
            g.drawString(value, x + (barWidth - fm.stringWidth(value)) / 2, y - 6);
            g.setColor(Theme.TEXT_MUTED);
            String label = fit(fm, item.label(), slot - 4);
            g.drawString(label, plot.x + i * slot + (slot - fm.stringWidth(label)) / 2, plot.y + plot.height + 20);
        }
    }
}
