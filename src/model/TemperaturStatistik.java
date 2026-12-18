package model;

/**
 * Laufende Temperatur-Statistik für EINE Maschine:
 * Anzahl der Messwerte, kleinster, größter und durchschnittlicher Wert.
 *
 * Es werden nicht alle Werte gespeichert, sondern nur Summe, Minimum und
 * Maximum mitgeführt. Daraus lässt sich der Durchschnitt jederzeit berechnen.
 */
public class TemperaturStatistik {

    private int anzahl;
    private double summe;
    private double minimum;
    private double maximum;

    public void hinzufuegen(double temperaturC) {
        if (anzahl == 0) {                       // erster Wert: ist gleichzeitig Min und Max
            minimum = temperaturC;
            maximum = temperaturC;
        } else {
            minimum = Math.min(minimum, temperaturC);
            maximum = Math.max(maximum, temperaturC);
        }
        summe += temperaturC;
        anzahl++;
    }

    public int getAnzahl()       { return anzahl; }
    public double getMinimum()   { return minimum; }
    public double getMaximum()   { return maximum; }

    public double getDurchschnitt() {
        return anzahl == 0 ? 0 : summe / anzahl;
    }
}
