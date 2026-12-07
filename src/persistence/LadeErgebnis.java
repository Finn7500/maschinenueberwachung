package persistence;

import java.util.List;

import model.Messwert;

/**
 * Ergebnis beim Laden einer Messwert-Datei:
 * die gültigen Messwerte UND die Fehlermeldungen zu kaputten Zeilen.
 * So kann der Controller beides anzeigen, statt beim ersten Fehler abzubrechen.
 */
public class LadeErgebnis {

    private final List<Messwert> messwerte;
    private final List<String> fehler;

    public LadeErgebnis(List<Messwert> messwerte, List<String> fehler) {
        this.messwerte = List.copyOf(messwerte);
        this.fehler = List.copyOf(fehler);
    }

    public List<Messwert> getMesswerte() { return messwerte; }
    public List<String> getFehler()            { return fehler; }
}
