/*
 * Projet : KHADAMAT
 * Fichier : VerificationPanel.java
 * Description : Ecran des demandes de verification : liste, CIN, photo de la carte, selfie, comparaison des noms, approbation et refus
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.panel;

import com.khadamat.admin.model.PhotoState;
import com.khadamat.admin.model.VerificationPhotos;
import com.khadamat.admin.model.VerificationView;
import com.khadamat.admin.service.VerificationService;
import com.khadamat.admin.ui.Theme;
import com.khadamat.admin.ui.component.Dialogs;
import com.khadamat.admin.ui.component.EntityTableModel;
import com.khadamat.admin.ui.component.EntityTableModel.Column;
import com.khadamat.admin.ui.component.ImagePanel;
import com.khadamat.admin.util.Async;
import com.khadamat.admin.util.Messages;
import com.khadamat.admin.util.NameMatcher;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Optional;
import javax.imageio.ImageIO;
import java.util.List;

public class VerificationPanel extends JPanel implements Refreshable {

    private final transient VerificationService service;
    private final long adminId;
    private final EntityTableModel<VerificationView> model = new EntityTableModel<>(List.of(
            new Column<VerificationView>(Messages.get("verif.col.name"), VerificationView::fullName),
            new Column<VerificationView>(Messages.get("verif.col.business"), VerificationView::businessName),
            new Column<VerificationView>(Messages.get("verif.col.city"), VerificationView::city),
            new Column<VerificationView>(Messages.get("verif.col.phone"), VerificationView::phone)));
    private final JTable table = new JTable(model);
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel nameValue = new JLabel("-");
    private final JLabel businessValue = new JLabel("-");
    private final JLabel emailValue = new JLabel("-");
    private final JLabel cinValue = new JLabel("-");
    private final ImagePanel cardImage = new ImagePanel();
    private final ImagePanel selfieImage = new ImagePanel();
    private final JLabel accountNameValue = new JLabel("-");
    private final JLabel cardNameValue = new JLabel("-");
    private final JLabel scoreValue = new JLabel(" ");
    private transient VerificationPhotos currentPhotos;
    private boolean photosLoaded;
    private long photosFor = -1;
    private final JButton refreshButton = new JButton(Messages.get("common.refresh"));
    private final JButton approveButton = new JButton(Messages.get("verif.approve"));
    private final JButton rejectButton = new JButton(Messages.get("verif.reject"));

    public VerificationPanel(VerificationService service, long adminId) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.adminId = adminId;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(refreshButton);
        top.add(statusLabel);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(Theme.ROW_HEIGHT);

        JPanel info = new JPanel(new GridLayout(0, 1, 2, 2));
        info.add(labelled("verif.field.name", nameValue));
        info.add(labelled("verif.field.business", businessValue));
        info.add(labelled("verif.field.email", emailValue));
        info.add(labelled("verif.field.cin", cinValue));

        JPanel photos = new JPanel(new GridLayout(1, 2, 10, 0));
        photos.add(titled("verif.photo.card", cardImage));
        photos.add(titled("verif.photo.selfie", selfieImage));

        JPanel names = new JPanel(new GridLayout(0, 1, 2, 2));
        names.setBorder(BorderFactory.createTitledBorder(Messages.get("verif.names.title")));
        names.add(labelled("verif.names.account", accountNameValue));
        names.add(labelled("verif.names.card", cardNameValue));
        names.add(scoreValue);

        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.add(photos, BorderLayout.CENTER);
        middle.add(names, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(approveButton);
        buttons.add(rejectButton);

        JPanel detail = new JPanel(new BorderLayout(0, 8));
        detail.setBorder(BorderFactory.createTitledBorder(Messages.get("verif.detail")));
        detail.add(info, BorderLayout.NORTH);
        detail.add(middle, BorderLayout.CENTER);
        detail.add(buttons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), detail);
        split.setResizeWeight(0.3);
        split.setDividerLocation(380);
        add(split, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelection();
            }
        });
        refreshButton.addActionListener(e -> refresh());
        approveButton.addActionListener(e -> approve());
        rejectButton.addActionListener(e -> reject());
        showSelection();
    }

    @Override
    public void refresh() {
        refreshButton.setEnabled(false);
        statusLabel.setText(Messages.get("common.loading"));
        Async.run(service::listPending, rows -> {
            model.setRows(rows);
            statusLabel.setText(rows.isEmpty() ? Messages.get("verif.empty") : Messages.format("verif.count", rows.size()));
            refreshButton.setEnabled(true);
            showSelection();
        }, error -> {
            statusLabel.setText(" ");
            refreshButton.setEnabled(true);
            Dialogs.error(this, error);
        });
    }

    private VerificationView selected() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null : model.rowAt(table.convertRowIndexToModel(viewRow));
    }

    private void showSelection() {
        VerificationView v = selected();
        nameValue.setText(v == null ? "-" : v.fullName() + "  (" + v.phone() + ")");
        businessValue.setText(v == null ? "-" : v.businessName() + " - " + v.city());
        emailValue.setText(v == null ? "-" : v.email());
        cinValue.setText(v == null ? "-" : v.cin());
        approveButton.setEnabled(v != null);
        rejectButton.setEnabled(v != null);
        loadPhotos(v);
    }

    /** Charge et dechiffre les photos hors du thread d'affichage (elles pesent quelques centaines de Ko). */
    private void loadPhotos(VerificationView v) {
        currentPhotos = null;
        photosLoaded = false;
        photosFor = v == null ? -1 : v.professionalId();
        cardImage.showMessage(v == null ? " " : Messages.get("common.loading"));
        selfieImage.showMessage(v == null ? " " : Messages.get("common.loading"));
        accountNameValue.setText(v == null ? "-" : v.fullName());
        cardNameValue.setText("-");
        showScore(null);
        if (v == null) {
            return;
        }
        final long id = v.professionalId();
        Async.run(() -> readPhotos(id, v.fullName()), loaded -> {
            if (id != photosFor) {
                return; // une autre ligne a ete choisie entre-temps
            }
            photosLoaded = true;
            currentPhotos = loaded.photos().orElse(null);
            showPhotos(loaded);
        }, error -> {
            if (id == photosFor) {
                cardImage.showMessage(Messages.get("verif.photo.error"));
                selfieImage.showMessage(Messages.get("verif.photo.error"));
            }
        });
    }

    private Loaded readPhotos(long id, String accountName) throws IOException {
        Optional<VerificationPhotos> photos = service.photos(id, accountName);
        BufferedImage card = null;
        BufferedImage selfie = null;
        if (photos.isPresent() && photos.get().state() == PhotoState.READY) {
            card = ImageIO.read(new ByteArrayInputStream(photos.get().cardImage()));
            selfie = ImageIO.read(new ByteArrayInputStream(photos.get().selfieImage()));
        }
        return new Loaded(photos, card, selfie);
    }

    private void showPhotos(Loaded loaded) {
        if (loaded.photos().isEmpty()) {
            cardImage.showMessage(Messages.get("verif.photo.none"));
            selfieImage.showMessage(Messages.get("verif.photo.none"));
            return;
        }
        VerificationPhotos photos = loaded.photos().get();
        cardNameValue.setText(photos.cardName());
        showScore(photos);
        switch (photos.state()) {
            case NO_KEY -> {
                cardImage.showMessage(Messages.get("verif.photo.nokey"));
                selfieImage.showMessage(Messages.get("verif.photo.nokey"));
            }
            case UNREADABLE -> {
                cardImage.showMessage(Messages.get("verif.photo.unreadable"));
                selfieImage.showMessage(Messages.get("verif.photo.unreadable"));
            }
            default -> {
                if (loaded.card() == null) {
                    cardImage.showMessage(Messages.get("verif.photo.unreadable"));
                } else {
                    cardImage.showImage(loaded.card());
                }
                if (loaded.selfie() == null) {
                    selfieImage.showMessage(Messages.get("verif.photo.unreadable"));
                } else {
                    selfieImage.showImage(loaded.selfie());
                }
            }
        }
    }

    private void showScore(VerificationPhotos photos) {
        if (photos == null) {
            scoreValue.setText(" ");
            return;
        }
        int score = photos.nameScore();
        String key = score >= NameMatcher.STRONG ? "verif.names.strong"
                : score >= NameMatcher.CHECK ? "verif.names.check" : "verif.names.different";
        scoreValue.setForeground(score >= NameMatcher.STRONG ? Theme.SUCCESS
                : score >= NameMatcher.CHECK ? Theme.WARNING : Theme.ERROR);
        scoreValue.setText(Messages.format(key, score));
    }

    private static JPanel labelled(String labelKey, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        JLabel label = new JLabel(Messages.get(labelKey));
        label.setForeground(Theme.TEXT_MUTED);
        label.setPreferredSize(new java.awt.Dimension(150, 20));
        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.CENTER);
        return row;
    }

    private static JPanel titled(String titleKey, ImagePanel image) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        JLabel title = new JLabel(Messages.get(titleKey));
        title.setForeground(Theme.TEXT_MUTED);
        panel.add(title, BorderLayout.NORTH);
        panel.add(image, BorderLayout.CENTER);
        return panel;
    }

    private record Loaded(Optional<VerificationPhotos> photos, BufferedImage card, BufferedImage selfie) {
    }

    private void approve() {
        VerificationView v = selected();
        if (v == null) {
            return;
        }
        boolean noPhotos = photosLoaded && currentPhotos == null && photosFor == v.professionalId();
        String message = Messages.format(noPhotos ? "verif.confirm.approve.nophotos" : "verif.confirm.approve",
                v.businessName());
        if (!Dialogs.confirm(this, message)) {
            return;
        }
        run(() -> service.approve(adminId, v.professionalId()));
    }

    private void reject() {
        VerificationView v = selected();
        if (v == null) {
            return;
        }
        String note = Dialogs.ask(this, Messages.get("verif.reject.prompt"));
        if (note == null) {
            return;
        }
        run(() -> service.reject(adminId, v.professionalId(), note));
    }

    private void run(Runnable action) {
        approveButton.setEnabled(false);
        rejectButton.setEnabled(false);
        Async.run(() -> {
            action.run();
            return Boolean.TRUE;
        }, ok -> refresh(), error -> {
            Dialogs.error(this, error);
            refresh();
        });
    }
}
