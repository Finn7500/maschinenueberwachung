package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * OBSERVER-PATTERN – Rolle: Subject (das Beobachtete).
 *
 * Verwaltet alle Maschinen und die Liste der angemeldeten Observer.
 * Kommt ein neuer Messwert rein, werden ALLE Observer benachrichtigt.
 *
 * Entscheidung: EIN zentrales Subject statt jede Maschine einzeln.
 * Vorteil: Observer melden sich einmal für alle Maschinen an, und
 * unbekannte Maschinen (M99) können hier zentral abgewiesen werden.
 */
public class Ueberwachung {

    // Map = Nachschlagetabelle: "M01" -> Maschine-Objekt
    private final Map<String, Maschine> maschinen = new LinkedHashMap<>();
    private final List<MaschinenObserver> observer = new ArrayList<>();
    private final Ereignisprotokoll protokoll;

    public Ueberwachung(Ereignisprotokoll protokoll) {
        this.protokoll = protokoll;
    }

    public void maschineHinzufuegen(Maschine maschine) {
        maschinen.put(maschine.getId(), maschine);
    }

    public List<Maschine> getMaschinen() {
        return List.copyOf(maschinen.values());
    }

    // ---------- Observer an- und abmelden ----------

    public void anmelden(MaschinenObserver o) {
        if (o != null && !observer.contains(o)) {    // nicht doppelt anmelden
            observer.add(o);
        }
    }

    public void abmelden(MaschinenObserver o) {
        observer.remove(o);
    }

    public boolean istAngemeldet(MaschinenObserver o) {
        return observer.contains(o);
    }

    public int getAnzahlObserver() {
        return observer.size();
    }

    // ---------- Kern: neuer Messwert ----------

    /**
     * Nimmt einen Messwert an, speichert ihn bei der Maschine und
     * benachrichtigt alle Observer.
     *
     * @return false, wenn die Maschine unbekannt ist (Datensatz abgewiesen)
     */
    public boolean verarbeiteMesswert(Messwert messwert) {
        Maschine maschine = maschinen.get(messwert.getMaschinenId());

        if (maschine == null) {
            protokoll.eintragen(messwert.getZeitpunkt(),
                    "Unbekannte Maschine " + messwert.getMaschinenId() + " - Datensatz abgewiesen");
            return false;
        }

        maschine.setAktuellerMesswert(messwert);
        benachrichtigeObserver(maschine, messwert);
        return true;
    }

    private void benachrichtigeObserver(Maschine maschine, Messwert messwert) {
        // Über eine Kopie laufen: Falls sich ein Observer währenddessen
        // abmeldet, gibt es so keinen Fehler (ConcurrentModificationException).
        for (MaschinenObserver o : List.copyOf(observer)) {
            o.aktualisiere(maschine, messwert);
        }
    }
}
