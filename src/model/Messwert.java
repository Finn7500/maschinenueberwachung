package model;

import java.time.LocalDateTime;

/**
 * Ein einzelner Messwert einer Maschine zu einem Zeitpunkt.
 * Entspricht genau einer Zeile aus messwerte.csv.
 *
 * Alle Attribute sind "final": Ein Messwert wird einmal erzeugt
 * und danach nie mehr verändert (eine Messung ist eine Tatsache).
 */
public class Messwert {

    private final LocalDateTime zeitpunkt;
    private final String maschinenId;
    private final double temperaturC;
    private final int drehzahlUMin;
    private final Status status;

    public Messwert(LocalDateTime zeitpunkt, String maschinenId,
                    double temperaturC, int drehzahlUMin, Status status) {
        this.zeitpunkt = zeitpunkt;
        this.maschinenId = maschinenId;
        this.temperaturC = temperaturC;
        this.drehzahlUMin = drehzahlUMin;
        this.status = status;
    }

    public LocalDateTime getZeitpunkt() { return zeitpunkt; }
    public String getMaschinenId()      { return maschinenId; }
    public double getTemperaturC()      { return temperaturC; }
    public int getDrehzahlUMin()        { return drehzahlUMin; }
    public Status getStatus()           { return status; }
}
