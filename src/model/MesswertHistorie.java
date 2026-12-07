package model;

import java.util.ArrayList;
import java.util.List;

/**
 * OBSERVER-PATTERN – Rolle: konkreter Observer (der dritte).
 *
 * Merkt sich jeden angenommenen Messwert. Diese Liste wird beim
 * Speichern in eine CSV-Datei geschrieben.
 *
 * Schönes Beispiel für den Nutzen des Patterns: Diese Klasse kam
 * nachträglich dazu, und an der Ueberwachung (Subject) musste dafür
 * keine einzige Zeile geändert werden – nur in Main anmelden.
 */
public class MesswertHistorie implements MaschinenObserver {

    private final List<Messwert> messwerte = new ArrayList<>();

    @Override
    public void aktualisiere(Maschine maschine, Messwert messwert) {
        messwerte.add(messwert);
    }

    /** Kopie zurückgeben, damit niemand von außen die Historie verändert. */
    public List<Messwert> getMesswerte() {
        return List.copyOf(messwerte);
    }

    public int getAnzahl() {
        return messwerte.size();
    }
}
