/*
 * Projet : KHADAMAT
 * Fichier : CsvExporter.java
 * Description : Mise en forme CSV (separateur point-virgule, compatible Excel francais) et ecriture de fichier
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import com.khadamat.admin.exception.KhadamatException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvExporter {

    private static final char SEPARATOR = ';';
    private static final String NEW_LINE = "\r\n";
    private static final String BOM = "﻿";

    private CsvExporter() {
    }

    /** Une cellule est entouree de guillemets si elle contient ; " ou un saut de ligne (les " sont doubles). */
    public static String escape(Object value) {
        String text = value == null ? "" : value.toString();
        if (text.indexOf(SEPARATOR) >= 0 || text.indexOf('"') >= 0 || text.indexOf('\n') >= 0
                || text.indexOf('\r') >= 0) {
            return '"' + text.replace("\"", "\"\"") + '"';
        }
        return text;
    }

    public static String format(List<String> headers, List<List<Object>> rows) {
        StringBuilder out = new StringBuilder();
        appendLine(out, List.copyOf(headers));
        for (List<Object> row : rows) {
            appendLine(out, row);
        }
        return out.toString();
    }

    private static void appendLine(StringBuilder out, List<?> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                out.append(SEPARATOR);
            }
            out.append(escape(cells.get(i)));
        }
        out.append(NEW_LINE);
    }

    /** Ecrit en UTF-8 avec BOM pour qu'Excel affiche correctement les accents. */
    public static void write(Path file, String csv) {
        try {
            Files.writeString(file, BOM + csv, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new KhadamatException("Impossible d'ecrire le fichier " + file.getFileName() + " : "
                    + e.getMessage(), e);
        }
    }
}
