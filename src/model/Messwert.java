package model;

import java.time.LocalDateTime;

/**
 * Ein einzelner Messwert einer Maschine zu einem Zeitpunkt.
 * Entspricht genau einer Zeile aus messwerte.csv.
 *
 * Alle Attribute sind "final": Ein Messwert wird einmal erzeugt
 * und danach nie mehr verändert (eine Messung ist eine Tatsache).
 *
 * Der Konstruktor prüft die Werte. Ein ungültiger Messwert
 * (z. B. negative Drehzahl) kann dadurch gar nicht erst entstehen.
 */
public class Messwert {

    /** Plausibilitätsgrenzen – alles außerhalb ist ein Messfehler, kein Alarm. */
    public static final double MIN_TEMPERATUR_C = -50;
    public static final double MAX_TEMPERATUR_C = 500;

    private final LocalDateTime zeitpunkt;
    private final String maschinenId;
    private final double temperaturC;
    private final int drehzahlUMin;
    private final Status status;

    public Messwert(LocalDateTime zeitpunkt, String maschinenId,
                    double temperaturC, int drehzahlUMin, Status status) {
        if (zeitpunkt == null) {
            throw new IllegalArgumentException("Zeitpunkt fehlt");
        }
        if (maschinenId == null || maschinenId.isBlank()) {
            throw new IllegalArgumentException("Maschinen-ID fehlt");
        }
        if (temperaturC < MIN_TEMPERATUR_C || temperaturC > MAX_TEMPERATUR_C) {
            throw new IllegalArgumentException("Temperatur unplausibel: " + temperaturC);
        }
        if (drehzahlUMin < 0) {
            throw new IllegalArgumentException("Drehzahl darf nicht negativ sein: " + drehzahlUMin);
        }
        if (status == null) {
            throw new IllegalArgumentException("Status fehlt");
        }
        this.zeitpunkt = zeitpunkt;
        this.maschinenId = maschinenId.trim().toUpperCase();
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
