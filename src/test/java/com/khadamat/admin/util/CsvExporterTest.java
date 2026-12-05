/*
 * Projet : KHADAMAT
 * Fichier : CsvExporterTest.java
 * Description : Tests unitaires de l'export CSV
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExporterTest {

    @Test
    void plainTextIsNotQuoted() {
        assertEquals("Casablanca", CsvExporter.escape("Casablanca"));
        assertEquals("", CsvExporter.escape(null));
        assertEquals("42", CsvExporter.escape(42));
    }

    @Test
    void separatorQuotesAndNewLinesAreProtected() {
        assertEquals("\"a;b\"", CsvExporter.escape("a;b"));
        assertEquals("\"il a dit \"\"ok\"\"\"", CsvExporter.escape("il a dit \"ok\""));
        assertEquals("\"ligne1\nligne2\"", CsvExporter.escape("ligne1\nligne2"));
    }

    @Test
    void formatBuildsHeaderThenRowsWithCrLf() {
        String csv = CsvExporter.format(List.of("Nom", "Ville"),
                List.of(Arrays.asList("Hassan", "Fès"), Arrays.asList("A;B", null)));
        assertEquals("Nom;Ville\r\nHassan;Fès\r\n\"A;B\";\r\n", csv);
    }

    @Test
    void writeUsesUtf8WithBom() throws Exception {
        Path file = Files.createTempFile("khadamat", ".csv");
        try {
            CsvExporter.write(file, "é;à\r\n");
            byte[] bytes = Files.readAllBytes(file);
            assertEquals((byte) 0xEF, bytes[0]);
            assertEquals((byte) 0xBB, bytes[1]);
            assertEquals((byte) 0xBF, bytes[2]);
            assertTrue(new String(bytes, StandardCharsets.UTF_8).endsWith("é;à\r\n"));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
