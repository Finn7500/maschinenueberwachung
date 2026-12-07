package persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Messwert;
import model.Status;

/** Speichern und Laden: Was rausgeschrieben wird, muss genauso wieder reinkommen. */
class MesswertCsvDateiTest {

    @TempDir
    Path tempOrdner;   // JUnit legt für jeden Test einen leeren Ordner an und räumt danach auf

    private final MesswertCsvDatei csv = new MesswertCsvDatei();

    @Test
    @DisplayName("Gespeicherte Messwerte werden identisch wieder geladen")
    void speichernUndLadenErgibtGleicheWerte() throws IOException {
        Path datei = tempOrdner.resolve("test.csv");
        List<Messwert> original = List.of(
                new Messwert(LocalDateTime.of(2026, 11, 17, 8, 1, 0), "M01", 85.5, 1400, Status.LAEUFT),
                new Messwert(LocalDateTime.of(2026, 11, 17, 8, 3, 0), "M03", 55, 0, Status.STOPP));

        csv.speichern(datei, original);
        LadeErgebnis geladen = csv.laden(datei);

        assertEquals(0, geladen.getFehler().size());
        assertEquals(2, geladen.getMesswerte().size());
        Messwert erster = geladen.getMesswerte().get(0);
        assertEquals(LocalDateTime.of(2026, 11, 17, 8, 1, 0), erster.getZeitpunkt());
        assertEquals("M01", erster.getMaschinenId());
        assertEquals(85.5, erster.getTemperaturC());
        assertEquals(1400, erster.getDrehzahlUMin());
        assertEquals(Status.LAEUFT, erster.getStatus());
    }

    @Test
    @DisplayName("Kaputte Zeilen werden übersprungen, gültige trotzdem geladen")
    void ungueltigeZeilenWerdenUebersprungen() throws IOException {
        Path datei = tempOrdner.resolve("kaputt.csv");
        Files.write(datei, List.of(
                MesswertCsvDatei.KOPFZEILE,
                "2026-11-17T08:00:00;M01;65;1200;LAEUFT",     // gültig
                "2026-11-17T08:01:00;M01;abc;1400;LAEUFT",    // Temperatur keine Zahl
                "2026-11-17T08:02:00;M02;68;-5;LAEUFT",       // negative Drehzahl
                "2026-11-17T08:03:00;M03;55"),                // zu wenige Spalten
                StandardCharsets.UTF_8);

        LadeErgebnis ergebnis = csv.laden(datei);

        assertEquals(1, ergebnis.getMesswerte().size());
        assertEquals(3, ergebnis.getFehler().size());
    }

    @Test
    @DisplayName("Die vorgegebene messwerte.csv wird vollständig gelesen")
    void vorgegebeneDateiWirdGelesen() throws IOException {
        LadeErgebnis ergebnis = csv.laden(Path.of("daten", "messwerte.csv"));

        assertEquals(5, ergebnis.getMesswerte().size());   // inkl. M99 – abgewiesen wird erst in der Ueberwachung
        assertEquals(0, ergebnis.getFehler().size());
    }

    @Test
    @DisplayName("Fehlende Datei führt zu einer IOException")
    void fehlendeDateiWirftIOException() {
        assertThrows(IOException.class, () -> csv.laden(tempOrdner.resolve("gibt-es-nicht.csv")));
    }
}
