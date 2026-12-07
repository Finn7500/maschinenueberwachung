package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Sammelt alle Ereignisse in der Reihenfolge, in der sie passiert sind. */
public class Ereignisprotokoll {

    private final List<Ereignis> ereignisse = new ArrayList<>();

    public void eintragen(LocalDateTime zeitpunkt, String beschreibung) {
        ereignisse.add(new Ereignis(zeitpunkt, beschreibung));
    }

    /** Gibt eine Kopie zurück – von außen kann so niemand Einträge löschen. */
    public List<Ereignis> getEreignisse() {
        return List.copyOf(ereignisse);
    }

    public int getAnzahl() {
        return ereignisse.size();
    }

    /** Alle Ereignisse ab Position "index" – praktisch, um nur die neuen anzuzeigen. */
    public List<Ereignis> getEreignisseAb(int index) {
        return List.copyOf(ereignisse.subList(index, ereignisse.size()));
    }
}
