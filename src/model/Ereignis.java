package model;

import java.time.LocalDateTime;

/** Ein Eintrag im Ereignisprotokoll (z. B. ein Alarm oder ein abgewiesener Datensatz). */
public class Ereignis {

    private final LocalDateTime zeitpunkt;
    private final String beschreibung;

    public Ereignis(LocalDateTime zeitpunkt, String beschreibung) {
        this.zeitpunkt = zeitpunkt;
        this.beschreibung = beschreibung;
    }

    public LocalDateTime getZeitpunkt() { return zeitpunkt; }
    public String getBeschreibung()     { return beschreibung; }
}
