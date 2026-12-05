/*
 * Projet : KHADAMAT
 * Fichier : ImagePanel.java
 * Description : Zone d'affichage d'une photo (ajustee a la zone, agrandissable d'un clic) ou d'un message a la place
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.util.Messages;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public class ImagePanel extends JComponent {

    private transient BufferedImage image;
    private String message = " ";

    public ImagePanel() {
        setPreferredSize(new Dimension(300, 210));
        setMinimumSize(new Dimension(120, 90));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (image != null) {
                    zoom();
                }
            }
        });
    }

    public void showImage(BufferedImage newImage) {
        this.image = newImage;
        setCursor(newImage == null ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(newImage == null ? null : Messages.get("verif.photo.zoom"));
        repaint();
    }

    public void showMessage(String text) {
        showImage(null);
        this.message = text;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(0xF1F3F7));
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (image != null) {
            double scale = Math.min((double) getWidth() / image.getWidth(), (double) getHeight() / image.getHeight());
            int w = (int) Math.round(image.getWidth() * scale);
            int h = (int) Math.round(image.getHeight() * scale);
            g2.drawImage(image, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        } else {
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.font(java.awt.Font.PLAIN, 13));
            FontMetrics fm = g2.getFontMetrics();
            drawCentered(g2, fm);
        }
        g2.setColor(Theme.BORDER);
        g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        g2.dispose();
    }

    /** Texte sur plusieurs lignes, coupe aux espaces selon la largeur disponible. */
    private void drawCentered(Graphics2D g2, FontMetrics fm) {
        int maxWidth = getWidth() - 24;
        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : message.split(" ")) {
            if (line.length() > 0 && fm.stringWidth(line + " " + word) > maxWidth) {
                lines.add(line.toString());
                line = new StringBuilder();
            }
            line.append(line.length() == 0 ? "" : " ").append(word);
        }
        lines.add(line.toString());
        int y = (getHeight() - lines.size() * fm.getHeight()) / 2 + fm.getAscent();
        for (String text : lines) {
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, y);
            y += fm.getHeight();
        }
    }

    private void zoom() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), Messages.get("verif.photo.zoom.title"),
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        JScrollPane scroll = new JScrollPane(new JLabel(new ImageIcon(image)));
        scroll.setPreferredSize(new Dimension(Math.min(image.getWidth() + 24, 1100), Math.min(image.getHeight() + 24, 760)));
        dialog.setContentPane(scroll);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
