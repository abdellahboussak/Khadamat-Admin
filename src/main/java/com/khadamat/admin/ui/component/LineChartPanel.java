/*
 * Projet : KHADAMAT
 * Fichier : LineChartPanel.java
 * Description : Courbe des reservations par jour (aire degradee, points et valeurs)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.model.DayCount;
import com.khadamat.admin.ui.Theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LineChartPanel extends AbstractChartPanel {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");

    private transient List<DayCount> data = List.of();

    public LineChartPanel(String title) {
        super(title);
    }

    public void setData(List<DayCount> newData) {
        this.data = List.copyOf(newData);
        repaint();
    }

    @Override
    protected boolean isEmpty() {
        return data.stream().mapToInt(DayCount::count).sum() == 0;
    }

    @Override
    protected void paintChart(Graphics2D g, Rectangle plot) {
        int step = axisStep(data.stream().mapToInt(DayCount::count).max().orElse(1));
        int max = step * 4;
        g.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = plot.y + plot.height - plot.height * i / 4;
            g.setColor(Theme.BORDER);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(plot.x, y, plot.x + plot.width, y);
            String label = String.valueOf(step * i);
            g.setColor(Theme.TEXT_MUTED);
            g.drawString(label, plot.x - 8 - fm.stringWidth(label), y + fm.getAscent() / 2 - 1);
        }
        int n = data.size();
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = n == 1 ? plot.x + plot.width / 2 : plot.x + plot.width * i / (n - 1);
            ys[i] = plot.y + plot.height - (int) Math.round(plot.height * (data.get(i).count() / (double) max));
        }
        Polygon area = new Polygon();
        area.addPoint(xs[0], plot.y + plot.height);
        for (int i = 0; i < n; i++) {
            area.addPoint(xs[i], ys[i]);
        }
        area.addPoint(xs[n - 1], plot.y + plot.height);
        Color top = new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 90);
        Color bottom = new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 8);
        g.setPaint(new GradientPaint(0, plot.y, top, 0, plot.y + plot.height, bottom));
        g.fillPolygon(area);

        g.setColor(Theme.PRIMARY);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawPolyline(xs, ys, n);
        int labelEvery = plot.width / Math.max(1, n) < 44 ? 2 : 1;
        for (int i = 0; i < n; i++) {
            g.setColor(Theme.CARD_BACKGROUND);
            g.fill(new Ellipse2D.Double(xs[i] - 5, ys[i] - 5, 10, 10));
            g.setColor(Theme.PRIMARY);
            g.setStroke(new BasicStroke(2.5f));
            g.draw(new Ellipse2D.Double(xs[i] - 5, ys[i] - 5, 10, 10));
            if (data.get(i).count() > 0) {
                g.setColor(Theme.TEXT);
                String value = String.valueOf(data.get(i).count());
                g.drawString(value, xs[i] - fm.stringWidth(value) / 2, ys[i] - 11);
            }
            if (i % labelEvery == 0) {
                g.setColor(Theme.TEXT_MUTED);
                String day = DAY.format(data.get(i).day());
                g.drawString(day, xs[i] - fm.stringWidth(day) / 2, plot.y + plot.height + 20);
            }
        }
    }
}
