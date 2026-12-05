/*
 * Projet : KHADAMAT
 * Fichier : Theme.java
 * Description : Apparence de l'application : police plus grande (FlatLaf), couleurs et dimensions communes
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

public final class Theme {

    public static final String FONT_FAMILY = "Segoe UI";

    public static final Color PRIMARY = new Color(0x1F6FEB);
    public static final Color SIDEBAR = new Color(0x14213D);
    public static final Color SIDEBAR_HOVER = new Color(0x1E3158);
    public static final Color SIDEBAR_ACTIVE = new Color(0x1F6FEB);
    public static final Color SIDEBAR_TEXT = new Color(0xE8EEF9);
    public static final Color SIDEBAR_MUTED = new Color(0x8FA3C4);
    public static final Color PAGE_BACKGROUND = new Color(0xF4F6FA);
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color BORDER = new Color(0xDDE3EC);
    public static final Color TEXT = new Color(0x1B2536);
    public static final Color TEXT_MUTED = new Color(0x6B778C);
    public static final Color ERROR = new Color(0xC62828);
    public static final Color SUCCESS = new Color(0x2EA043);
    public static final Color WARNING = new Color(0xF0883E);

    /** Couleurs des series des graphiques. */
    public static final Color[] CHART_COLORS = {
            new Color(0x1F6FEB), new Color(0x2EA043), new Color(0xF0883E),
            new Color(0x8957E5), new Color(0xDA3633), new Color(0x0EA5A5)};

    public static final Font TITLE = font(Font.BOLD, 22);
    public static final Font PAGE_TITLE = font(Font.BOLD, 24);
    public static final Font BODY = font(Font.PLAIN, 14);
    public static final Font SMALL = font(Font.PLAIN, 13);

    public static final int ROW_HEIGHT = 32;

    private Theme() {
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static void install() {
        UIManager.put("defaultFont", font(Font.PLAIN, 14));
        UIManager.put("TableHeader.font", font(Font.BOLD, 14));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        FlatLightLaf.setup();
    }
}
