/*
 * Projet : KHADAMAT
 * Fichier : CsvExportButton.java
 * Description : Bouton "Exporter en CSV" : exporte le tableau tel qu'affiche (filtres et tri compris)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.util.CsvExporter;
import com.khadamat.admin.util.Messages;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class CsvExportButton {

    private CsvExportButton() {
    }

    /** @param baseName debut du nom de fichier propose, sans extension (ex. "utilisateurs") */
    public static JButton create(JTable table, String baseName) {
        JButton button = new JButton(Messages.get("export.csv"));
        button.addActionListener(e -> export(SwingUtilities.getWindowAncestor(button), table, baseName));
        return button;
    }

    static void export(Component parent, JTable table, String baseName) {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, Messages.get("export.empty"), Messages.get("app.title"),
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(Messages.get("export.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new File(baseName + "_" + LocalDate.now() + ".csv"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File chosen = chooser.getSelectedFile();
        if (!chosen.getName().toLowerCase().endsWith(".csv")) {
            chosen = new File(chosen.getParentFile(), chosen.getName() + ".csv");
        }
        try {
            Path path = chosen.toPath();
            CsvExporter.write(path, CsvExporter.format(headers(table), rows(table)));
            JOptionPane.showMessageDialog(parent, Messages.format("export.done", table.getRowCount(), path),
                    Messages.get("app.title"), JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            Dialogs.error(parent, ex);
        }
    }

    private static List<String> headers(JTable table) {
        List<String> headers = new ArrayList<>();
        for (int c = 0; c < table.getColumnCount(); c++) {
            headers.add(table.getColumnName(c));
        }
        return headers;
    }

    /** Lignes dans l'ordre affiche (tri applique). */
    private static List<List<Object>> rows(JTable table) {
        List<List<Object>> rows = new ArrayList<>();
        for (int r = 0; r < table.getRowCount(); r++) {
            List<Object> row = new ArrayList<>();
            for (int c = 0; c < table.getColumnCount(); c++) {
                row.add(table.getValueAt(r, c));
            }
            rows.add(row);
        }
        return rows;
    }
}
