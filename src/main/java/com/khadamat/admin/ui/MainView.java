/*
 * Projet : KHADAMAT
 * Fichier : MainView.java
 * Description : Contenu de la fenetre principale : menu lateral groupe, en-tete de page, carte utilisateur et ecrans
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui;

import com.khadamat.admin.model.User;
import com.khadamat.admin.service.AppServices;
import com.khadamat.admin.ui.component.NavButton;
import com.khadamat.admin.ui.panel.AuditPanel;
import com.khadamat.admin.ui.panel.BookingsPanel;
import com.khadamat.admin.ui.panel.CategoriesPanel;
import com.khadamat.admin.ui.panel.DashboardPanel;
import com.khadamat.admin.ui.panel.ProfessionalsPanel;
import com.khadamat.admin.ui.panel.Refreshable;
import com.khadamat.admin.ui.panel.ReportsPanel;
import com.khadamat.admin.ui.panel.UsersPanel;
import com.khadamat.admin.ui.panel.VerificationPanel;
import com.khadamat.admin.util.Initials;
import com.khadamat.admin.util.Messages;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainView extends JPanel {

    /** groupe du menu puis les ecrans qu'il contient (cles de messages_fr.properties). */
    private static final String[][] MENU = {
            {"overview", "dashboard", "professionals"},
            {"moderation", "verifications", "reports"},
            {"management", "users", "bookings", "categories"},
            {"system", "audit"}};

    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSubtitle = new JLabel();

    private final java.util.Map<String, JComponent> screens = new java.util.HashMap<>();

    public MainView(User admin, AppServices services, Runnable onLogout) {
        super(new BorderLayout());
        add(buildSidebar(admin, services, onLogout), BorderLayout.WEST);

        center.setBackground(Theme.PAGE_BACKGROUND);
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.PAGE_BACKGROUND);
        right.add(buildHeader(), BorderLayout.NORTH);
        right.add(center, BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);
        showPage("dashboard", screens.get("dashboard"));
    }

    private JPanel buildSidebar(User admin, AppServices services, Runnable onLogout) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(270, 0));

        JLabel brand = new JLabel(Messages.get("login.title"));
        brand.setForeground(Color.WHITE);
        brand.setFont(Theme.font(java.awt.Font.BOLD, 28));
        brand.setBorder(BorderFactory.createEmptyBorder(28, 28, 0, 12));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tagline = new JLabel(Messages.get("sidebar.tagline"));
        tagline.setForeground(Theme.SIDEBAR_MUTED);
        tagline.setFont(Theme.SMALL);
        tagline.setBorder(BorderFactory.createEmptyBorder(2, 28, 22, 12));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(tagline);

        ButtonGroup group = new ButtonGroup();
        for (String[] entry : MENU) {
            JLabel groupLabel = new JLabel(Messages.get("group." + entry[0]).toUpperCase(Locale.ROOT));
            groupLabel.setForeground(Theme.SIDEBAR_MUTED);
            groupLabel.setFont(Theme.font(java.awt.Font.BOLD, 12));
            groupLabel.setBorder(BorderFactory.createEmptyBorder(16, 28, 6, 12));
            groupLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(groupLabel);
            for (int i = 1; i < entry.length; i++) {
                String key = entry[i];
                JComponent screen = createScreen(key, admin, services);
                center.add(screen, key);
                screens.put(key, screen);
                NavButton button = new NavButton(Messages.get("menu." + key));
                button.addActionListener(e -> showPage(key, screen));
                group.add(button);
                sidebar.add(button);
                if ("dashboard".equals(key)) {
                    button.setSelected(true);
                }
            }
        }
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(buildUserCard(admin, onLogout));
        return sidebar;
    }

    private JPanel buildUserCard(User admin, Runnable onLogout) {
        JPanel card = new JPanel(new BorderLayout(12, 10));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 24, 22, 24));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel identity = new JPanel(new BorderLayout(12, 0));
        identity.setOpaque(false);
        identity.add(new Avatar(Initials.of(admin.fullName())), BorderLayout.WEST);
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(admin.fullName());
        name.setForeground(Color.WHITE);
        name.setFont(Theme.font(java.awt.Font.BOLD, 15));
        JLabel role = new JLabel(Messages.get("role.ADMIN"));
        role.setForeground(Theme.SIDEBAR_MUTED);
        role.setFont(Theme.SMALL);
        names.add(Box.createVerticalGlue());
        names.add(name);
        names.add(role);
        names.add(Box.createVerticalGlue());
        identity.add(names, BorderLayout.CENTER);
        card.add(identity, BorderLayout.NORTH);

        JButton logout = new JButton(Messages.get("main.logout"));
        logout.setFont(Theme.font(java.awt.Font.BOLD, 14));
        logout.setBackground(Theme.SIDEBAR_HOVER);
        logout.setForeground(Color.WHITE);
        logout.putClientProperty("FlatLaf.style", "borderWidth: 0; arc: 12; margin: 8,14,8,14");
        logout.addActionListener(e -> onLogout.run());
        card.add(logout, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD_BACKGROUND);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(18, 28, 16, 28)));
        pageTitle.setFont(Theme.PAGE_TITLE);
        pageTitle.setForeground(Theme.TEXT);
        pageSubtitle.setFont(Theme.BODY);
        pageSubtitle.setForeground(Theme.TEXT_MUTED);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(pageSubtitle);
        header.add(titles, BorderLayout.CENTER);

        JLabel date = new JLabel(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH).format(LocalDate.now()),
                SwingConstants.RIGHT);
        date.setFont(Theme.BODY);
        date.setForeground(Theme.TEXT_MUTED);
        JPanel dateBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        dateBox.setOpaque(false);
        dateBox.add(date);
        header.add(dateBox, BorderLayout.EAST);
        return header;
    }

    private void showPage(String key, JComponent screen) {
        pageTitle.setText(Messages.get("menu." + key));
        pageSubtitle.setText(Messages.get("page." + key));
        cards.show(center, key);
        if (screen instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
    }

    private static JComponent createScreen(String key, User admin, AppServices s) {
        return switch (key) {
            case "dashboard" -> new DashboardPanel(s.stats());
            case "professionals" -> new ProfessionalsPanel(s.risks(), s.users(), admin.id());
            case "verifications" -> new VerificationPanel(s.verification(), admin.id());
            case "reports" -> new ReportsPanel(s.reports(), admin.id());
            case "users" -> new UsersPanel(s.users(), admin.id());
            case "bookings" -> new BookingsPanel(s.bookings());
            case "categories" -> new CategoriesPanel(s.categories(), admin.id());
            case "audit" -> new AuditPanel(s.auditLog());
            default -> comingSoon(key);
        };
    }

    private static JPanel comingSoon(String key) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.PAGE_BACKGROUND);
        panel.add(new JLabel(Messages.format("main.coming", "5"), SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }

    /** Rond bleu avec les initiales de l'administrateur. */
    private static final class Avatar extends JComponent {

        private final String initials;

        Avatar(String initials) {
            this.initials = initials;
            setPreferredSize(new Dimension(44, 44));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(Theme.SIDEBAR_ACTIVE);
            g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g.setColor(Color.WHITE);
            g.setFont(Theme.font(java.awt.Font.BOLD, 16));
            var fm = g.getFontMetrics();
            g.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
