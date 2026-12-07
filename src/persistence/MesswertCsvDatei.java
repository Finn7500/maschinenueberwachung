package persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import model.Messwert;
import model.Status;

/**
 * PERSISTENZ: Speichert und lädt Messwerte als CSV-Datei.
 *
 * Gleiches Format wie die vorgegebene messwerte.csv:
 *   zeitpunkt;maschine_id;temperatur_c;drehzahl_u_min;status
 *   2026-11-17T08:01:00;M01;85.0;1400;LAEUFT
 *
 * Beim Laden werden kaputte Zeilen übersprungen und gemeldet,
 * die gültigen Zeilen werden trotzdem übernommen.
 */
public class MesswertCsvDatei {

    public static final String KOPFZEILE = "zeitpunkt;maschine_id;temperatur_c;drehzahl_u_min;status";
    private static final String TRENNER = ";";
    private static final int SPALTEN = 5;
    private static final DateTimeFormatter ZEITFORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    // ---------------- Speichern ----------------

    public void speichern(Path datei, List<Messwert> messwerte) throws IOException {
        List<String> zeilen = new ArrayList<>();
        zeilen.add(KOPFZEILE);
        for (Messwert m : messwerte) {
            zeilen.add(m.getZeitpunkt().format(ZEITFORMAT) + TRENNER
                    + m.getMaschinenId() + TRENNER
                    + m.getTemperaturC() + TRENNER          // Punkt als Dezimaltrenner, z. B. 85.0
                    + m.getDrehzahlUMin() + TRENNER
                    + m.getStatus());
        }
        if (datei.getParent() != null) {
            Files.createDirectories(datei.getParent());     // Ordner anlegen, falls er fehlt
        }
        Files.write(datei, zeilen, StandardCharsets.UTF_8);
    }

    // ---------------- Laden ----------------

    public LadeErgebnis laden(Path datei) throws IOException {
        List<String> zeilen = Files.readAllLines(datei, StandardCharsets.UTF_8);
        List<Messwert> messwerte = new ArrayList<>();
        List<String> fehler = new ArrayList<>();

        for (int i = 1; i < zeilen.size(); i++) {           // i = 0 ist die Kopfzeile
            String zeile = zeilen.get(i).trim();
            if (zeile.isEmpty()) {
                continue;
            }
            try {
                messwerte.add(zeileUmwandeln(zeile));
            } catch (IllegalArgumentException e) {
                fehler.add("Zeile " + (i + 1) + " übersprungen: " + e.getMessage());
            }
        }
        return new LadeErgebnis(messwerte, fehler);
    }

    /** Wandelt eine CSV-Zeile in einen Messwert um. Wirft eine Exception, wenn etwas nicht passt. */
    private Messwert zeileUmwandeln(String zeile) {
        String[] teile = zeile.split(TRENNER);
        if (teile.length != SPALTEN) {
            throw new IllegalArgumentException(SPALTEN + " Spalten erwartet, " + teile.length + " gefunden");
        }
        LocalDateTime zeitpunkt = zeitpunktLesen(teile[0]);
        String maschinenId      = teile[1].trim();
        double temperatur       = zahlLesen(teile[2], "Temperatur");
        int drehzahl            = ganzzahlLesen(teile[3], "Drehzahl");
        Status status           = Status.vonText(teile[4]);

        // Die restliche Prüfung (negative Drehzahl usw.) macht der Messwert-Konstruktor selbst
        return new Messwert(zeitpunkt, maschinenId, temperatur, drehzahl, status);
    }

    private LocalDateTime zeitpunktLesen(String text) {
        try {
            return LocalDateTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ungültiger Zeitpunkt \"" + text.trim() + "\"");
        }
    }

    private int ganzzahlLesen(String text, String feld) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(feld + " ist keine ganze Zahl: \"" + text.trim() + "\"");
        }
    }

    private double zahlLesen(String text, String feld) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(feld + " ist keine Zahl: \"" + text.trim() + "\"");
        }
    }
}
