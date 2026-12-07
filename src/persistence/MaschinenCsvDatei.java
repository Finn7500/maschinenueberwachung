package persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import model.Maschine;

/**
 * PERSISTENZ: Liest die Maschinen-Stammdaten aus einer CSV-Datei.
 *
 * Format (Semikolon getrennt, erste Zeile = Kopfzeile):
 *   id;name;max_temperatur_c;max_drehzahl_u_min
 *   M01;Drehmaschine;80;3000
 *
 * Stammdaten sind Pflicht: Ist eine Zeile kaputt, wird das Laden
 * komplett abgebrochen (lieber gar nicht starten als mit falschen Grenzwerten).
 */
public class MaschinenCsvDatei {

    private static final String TRENNER = ";";
    private static final int SPALTEN = 4;

    public List<Maschine> laden(Path datei) throws IOException {
        List<String> zeilen = Files.readAllLines(datei, StandardCharsets.UTF_8);
        List<Maschine> maschinen = new ArrayList<>();

        for (int i = 1; i < zeilen.size(); i++) {           // i = 0 ist die Kopfzeile
            String zeile = zeilen.get(i).trim();
            if (zeile.isEmpty()) {
                continue;                                    // Leerzeilen ignorieren
            }
            String[] teile = zeile.split(TRENNER);
            if (teile.length != SPALTEN) {
                throw new IOException(datei.getFileName() + ", Zeile " + (i + 1)
                        + ": " + SPALTEN + " Spalten erwartet, " + teile.length + " gefunden");
            }
            try {
                maschinen.add(new Maschine(
                        teile[0].trim(),
                        teile[1].trim(),
                        Double.parseDouble(teile[2].trim()),
                        Integer.parseInt(teile[3].trim())));
            } catch (IllegalArgumentException e) {           // fängt auch NumberFormatException
                throw new IOException(datei.getFileName() + ", Zeile " + (i + 1) + ": " + e.getMessage());
            }
        }
        return maschinen;
    }
}
