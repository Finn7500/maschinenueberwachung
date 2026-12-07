package model;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * Erzeugt zufällige, aber realistische Messwerte für eine Maschine.
 * Ersetzt echte Sensoren (später z. B. ein ESP32).
 *
 * Liegt im Model, weil er nur Daten erzeugt – keine Ein-/Ausgabe.
 * Den Takt (1 Messung pro Sekunde) steuert der Controller.
 */
public class Simulator {

    private final Random zufall;

    public Simulator() {
        this(new Random());
    }

    /** Mit festem Random (z. B. new Random(42)) sind die Werte reproduzierbar – gut für Tests. */
    public Simulator(Random zufall) {
        this.zufall = zufall;
    }

    public Messwert erzeugeMesswert(Maschine maschine, LocalDateTime zeitpunkt) {
        // In 15 % der Fälle steht die Maschine still
        if (zufall.nextInt(100) < 15) {
            double ruheTemperatur = 20 + zufall.nextDouble() * 20;        // 20–40 °C
            return new Messwert(zeitpunkt, maschine.getId(), runden(ruheTemperatur), 0, Status.STOPP);
        }

        // Sonst: 60 % bis 115 % des Grenzwerts -> ab und zu ein Alarm
        double temperatur = maschine.getMaxTemperaturC() * (0.60 + zufall.nextDouble() * 0.55);
        int drehzahl = (int) (maschine.getMaxDrehzahlUMin() * (0.30 + zufall.nextDouble() * 0.85));
        return new Messwert(zeitpunkt, maschine.getId(), runden(temperatur), drehzahl, Status.LAEUFT);
    }

    /** Auf eine Nachkommastelle runden, z. B. 82.3471 -> 82.3 */
    private double runden(double wert) {
        return Math.round(wert * 10) / 10.0;
    }
}
