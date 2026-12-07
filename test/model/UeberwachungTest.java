package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests für das Observer-Pattern und die Grenzwertregeln.
 * Die ersten vier Fälle entsprechen genau docs/vorgaben/erwartete_ergebnisse.txt.
 */
class UeberwachungTest {

    private static final LocalDateTime ZEIT = LocalDateTime.of(2026, 11, 17, 8, 0, 0);

    private Ereignisprotokoll protokoll;
    private Ueberwachung ueberwachung;
    private AlarmObserver alarm;
    private ZaehlObserver zaehler;

    /** Test-Observer: merkt sich nur, wie oft er benachrichtigt wurde. */
    private static class ZaehlObserver implements MaschinenObserver {
        final List<Messwert> empfangen = new ArrayList<>();

        @Override
        public void aktualisiere(Maschine maschine, Messwert messwert) {
            empfangen.add(messwert);
        }
    }

    @BeforeEach
    void aufbauen() {
        protokoll = new Ereignisprotokoll();
        ueberwachung = new Ueberwachung(protokoll);
        ueberwachung.maschineHinzufuegen(new Maschine("M01", "Drehmaschine", 80, 3000));
        ueberwachung.maschineHinzufuegen(new Maschine("M02", "Fraesmaschine", 75, 6000));
        ueberwachung.maschineHinzufuegen(new Maschine("M03", "Bohrmaschine", 70, 2500));

        alarm = new AlarmObserver(protokoll);
        zaehler = new ZaehlObserver();
        ueberwachung.anmelden(alarm);
        ueberwachung.anmelden(zaehler);
    }

    @Test
    @DisplayName("M01 bei 85 °C löst Temperaturalarm aus")
    void temperaturUeberGrenzwertLoestAlarmAus() {
        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M01", 85, 1400, Status.LAEUFT));

        assertEquals(1, protokoll.getAnzahl());
        assertTrue(protokoll.getEreignisse().get(0).getBeschreibung().startsWith("TEMPERATURALARM M01"));
    }

    @Test
    @DisplayName("M02 bei 6500 U/min löst Drehzahlalarm aus")
    void drehzahlUeberGrenzwertLoestAlarmAus() {
        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M02", 68, 6500, Status.LAEUFT));

        assertEquals(1, protokoll.getAnzahl());
        assertTrue(protokoll.getEreignisse().get(0).getBeschreibung().startsWith("DREHZAHLALARM M02"));
    }

    @Test
    @DisplayName("M03 im Normalbereich: kein Alarm")
    void keinAlarmImNormalbereich() {
        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M03", 55, 0, Status.STOPP));

        assertEquals(0, protokoll.getAnzahl());
        assertEquals(1, zaehler.empfangen.size());   // Observer wurde trotzdem informiert
    }

    @Test
    @DisplayName("M99 ist unbekannt: Datensatz wird abgewiesen und protokolliert")
    void unbekannteMaschineWirdAbgewiesen() {
        boolean angenommen = ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M99", 40, 800, Status.LAEUFT));

        assertFalse(angenommen);
        assertEquals(0, zaehler.empfangen.size());   // kein Observer bekommt ungültige Daten
        assertTrue(protokoll.getEreignisse().get(0).getBeschreibung().contains("Unbekannte Maschine M99"));
    }

    @Test
    @DisplayName("Genau auf dem Grenzwert (80 °C) gibt es noch keinen Alarm")
    void genauAufGrenzwertKeinAlarm() {
        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M01", 80, 3000, Status.LAEUFT));

        assertEquals(0, protokoll.getAnzahl());
    }

    @Test
    @DisplayName("Abgemeldeter Alarm-Observer reagiert nicht mehr, andere schon")
    void abgemeldeterObserverWirdNichtBenachrichtigt() {
        ueberwachung.abmelden(alarm);

        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M01", 85, 1400, Status.LAEUFT));

        assertEquals(0, protokoll.getAnzahl());       // kein Alarm
        assertEquals(1, zaehler.empfangen.size());   // der andere Observer läuft weiter
    }

    @Test
    @DisplayName("Ein Observer kann nicht doppelt angemeldet werden")
    void observerWirdNichtDoppeltAngemeldet() {
        ueberwachung.anmelden(zaehler);   // zweites Mal

        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M03", 50, 1000, Status.LAEUFT));

        assertEquals(2, ueberwachung.getAnzahlObserver());
        assertEquals(1, zaehler.empfangen.size());
    }

    @Test
    @DisplayName("Angenommener Messwert wird zum aktuellen Wert der Maschine")
    void aktuellerMesswertWirdGesetzt() {
        Messwert m = new Messwert(ZEIT, "m02", 60, 2000, Status.LAEUFT);   // Kleinschreibung erlaubt

        ueberwachung.verarbeiteMesswert(m);

        assertEquals(m, ueberwachung.getMaschinen().get(1).getAktuellerMesswert());
    }
}
