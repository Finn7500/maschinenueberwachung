package model;

/**
 * Eine überwachte Maschine mit ihren Grenzwerten (aus maschinen.csv)
 * und dem zuletzt gemessenen Wert.
 *
 * Die Grenzwert-Prüfung steckt hier, weil die Maschine ihre eigenen
 * Grenzwerte kennt ("Information Expert": wer die Daten hat, macht die Regel).
 */
public class Maschine {

    private final String id;
    private final String name;
    private final double maxTemperaturC;
    private final int maxDrehzahlUMin;
    private Messwert aktuellerMesswert;   // null, solange noch nichts gemessen wurde

    public Maschine(String id, String name, double maxTemperaturC, int maxDrehzahlUMin) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Maschinen-ID fehlt");
        }
        if (maxTemperaturC <= 0 || maxDrehzahlUMin <= 0) {
            throw new IllegalArgumentException("Grenzwerte müssen größer als 0 sein (" + id + ")");
        }
        this.id = id.trim().toUpperCase();
        this.name = name;
        this.maxTemperaturC = maxTemperaturC;
        this.maxDrehzahlUMin = maxDrehzahlUMin;
    }

    /** Regel: Alarm erst, wenn der Wert ÜBER dem Maximum liegt (genau 80 °C ist noch ok). */
    public boolean istTemperaturZuHoch(Messwert messwert) {
        return messwert.getTemperaturC() > maxTemperaturC;
    }

    public boolean istDrehzahlZuHoch(Messwert messwert) {
        return messwert.getDrehzahlUMin() > maxDrehzahlUMin;
    }

    public String getId()                  { return id; }
    public String getName()                { return name; }
    public double getMaxTemperaturC()      { return maxTemperaturC; }
    public int getMaxDrehzahlUMin()        { return maxDrehzahlUMin; }
    public Messwert getAktuellerMesswert() { return aktuellerMesswert; }

    /**
     * Ohne "public" = nur Klassen im selben Package (model) dürfen das aufrufen.
     * So kann z. B. die View den Messwert nicht heimlich verändern –
     * neue Werte laufen immer über Ueberwachung.verarbeiteMesswert().
     */
    void setAktuellerMesswert(Messwert messwert) {
        this.aktuellerMesswert = messwert;
    }
}
