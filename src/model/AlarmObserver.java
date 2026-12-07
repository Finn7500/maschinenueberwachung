package model;

/**
 * OBSERVER-PATTERN – Rolle: konkreter Observer.
 *
 * Prüft jeden neuen Messwert gegen die Grenzwerte der Maschine und
 * trägt Alarme ins Ereignisprotokoll ein. Liegt im Model, weil
 * "Grenzwert überschritten?" eine fachliche Regel ist – keine Ausgabe!
 */
public class AlarmObserver implements MaschinenObserver {

    private final Ereignisprotokoll protokoll;

    public AlarmObserver(Ereignisprotokoll protokoll) {
        this.protokoll = protokoll;
    }

    @Override
    public void aktualisiere(Maschine maschine, Messwert messwert) {
        if (maschine.istTemperaturZuHoch(messwert)) {
            protokoll.eintragen(messwert.getZeitpunkt(),
                    "TEMPERATURALARM " + maschine.getId() + ": "
                    + messwert.getTemperaturC() + " °C > " + maschine.getMaxTemperaturC() + " °C");
        }
        if (maschine.istDrehzahlZuHoch(messwert)) {
            protokoll.eintragen(messwert.getZeitpunkt(),
                    "DREHZAHLALARM " + maschine.getId() + ": "
                    + messwert.getDrehzahlUMin() + " U/min > " + maschine.getMaxDrehzahlUMin() + " U/min");
        }
    }
}
