package controller;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import model.AlarmObserver;
import model.Ereignis;
import model.Ereignisprotokoll;
import model.Maschine;
import model.MaschinenObserver;
import model.MesswertHistorie;
import model.Messwert;
import model.Simulator;
import model.StatistikObserver;
import model.Status;
import model.Ueberwachung;
import persistence.LadeErgebnis;
import persistence.MesswertCsvDatei;
import view.AnzeigeObserver;
import view.KonsolenView;

/**
 * CONTROLLER: nimmt die Menüauswahl entgegen, ruft Model bzw. Persistenz
 * auf und sagt der View, was sie anzeigen soll. Trifft selbst keine
 * Fachentscheidungen (z. B. "ist das ein Alarm?" – das macht das Model).
 */
public class UeberwachungsController {

    private static final String STANDARD_LADEDATEI     = "daten/messwerte.csv";
    private static final String STANDARD_SPEICHERDATEI = "daten/messwerte_gespeichert.csv";

    private final Ueberwachung ueberwachung;
    private final Ereignisprotokoll protokoll;
    private final MesswertHistorie historie;
    private final Simulator simulator;
    private final MesswertCsvDatei messwertDatei;
    private final KonsolenView view;
    private final AlarmObserver alarmObserver;
    private final AnzeigeObserver anzeigeObserver;
    private final StatistikObserver statistikObserver;

    public UeberwachungsController(Ueberwachung ueberwachung, Ereignisprotokoll protokoll,
                                   MesswertHistorie historie, Simulator simulator,
                                   MesswertCsvDatei messwertDatei, KonsolenView view,
                                   AlarmObserver alarmObserver, AnzeigeObserver anzeigeObserver,
                                   StatistikObserver statistikObserver) {
        this.ueberwachung = ueberwachung;
        this.protokoll = protokoll;
        this.historie = historie;
        this.simulator = simulator;
        this.messwertDatei = messwertDatei;
        this.view = view;
        this.alarmObserver = alarmObserver;
        this.anzeigeObserver = anzeigeObserver;
        this.statistikObserver = statistikObserver;
    }

    /** Hauptschleife: Menü zeigen, Auswahl lesen, reagieren – bis "0". */
    public void start() {
        boolean laeuft = true;
        while (laeuft) {
            view.zeigeMenue(ueberwachung.istAngemeldet(alarmObserver),
                            ueberwachung.istAngemeldet(anzeigeObserver));
            String auswahl = view.leseEingabe("Auswahl");

            switch (auswahl) {
                case "1" -> view.zeigeMaschinen(ueberwachung.getMaschinen());
                case "2" -> messwertEingeben();
                case "3" -> simulationStarten();
                case "4" -> messwerteLaden();
                case "5" -> messwerteSpeichern();
                case "6" -> view.zeigeProtokoll(protokoll.getEreignisse());
                case "7" -> umschalten(alarmObserver, "Alarm-Observer");
                case "8" -> umschalten(anzeigeObserver, "Anzeige-Observer");
                case "9" -> view.zeigeStatistik(ueberwachung.getMaschinen(), statistikObserver.getStatistiken());
                case "0" -> laeuft = false;
                default  -> view.zeigeFehler("Unbekannte Auswahl: " + auswahl);
            }
        }
        view.zeigeMeldung("Programm beendet.");
    }

    // ---------------- Menüpunkte ----------------

    private void messwertEingeben() {
        try {
            String id     = view.leseEingabe("Maschinen-ID (z. B. M01)");
            double temp   = Double.parseDouble(view.leseEingabe("Temperatur in °C").replace(',', '.'));
            int drehzahl  = Integer.parseInt(view.leseEingabe("Drehzahl in U/min"));
            Status status = Status.vonText(view.leseEingabe("Status (LAEUFT/STOPP)"));

            verarbeiteUndZeige(new Messwert(jetzt(), id, temp, drehzahl, status));

        } catch (NumberFormatException e) {
            view.zeigeFehler("Bitte eine gültige Zahl eingeben.");
        } catch (IllegalArgumentException e) {
            // z. B. Status "KAPUTT" oder negative Drehzahl (Prüfung im Messwert-Konstruktor)
            view.zeigeFehler("Ungültige Eingabe: " + e.getMessage());
        }
    }

    /** Zeitgesteuerte Simulation: pro Sekunde ein neuer Messwert für jede Maschine. */
    private void simulationStarten() {
        int schritte;
        try {
            schritte = Integer.parseInt(view.leseEingabeMitVorschlag("Anzahl Schritte", "5"));
        } catch (NumberFormatException e) {
            view.zeigeFehler("Bitte eine ganze Zahl eingeben.");
            return;
        }
        if (schritte < 1 || schritte > 100) {
            view.zeigeFehler("Bitte zwischen 1 und 100 Schritte wählen.");
            return;
        }

        view.zeigeMeldung("Simulation läuft (" + schritte + " Schritte, 1 Sekunde Takt) ...");
        for (int i = 1; i <= schritte; i++) {
            for (Maschine maschine : ueberwachung.getMaschinen()) {
                verarbeiteUndZeige(simulator.erzeugeMesswert(maschine, jetzt()));
            }
            if (i < schritte) {
                warten(1000);
            }
        }
        view.zeigeMeldung("Simulation beendet.");
    }

    private void messwerteLaden() {
        String datei = view.leseEingabeMitVorschlag("Datei", STANDARD_LADEDATEI);
        try {
            LadeErgebnis ergebnis = messwertDatei.laden(Path.of(datei));
            view.zeigeWarnungen(ergebnis.getFehler());

            // Geladene Werte laufen ganz normal durch die Ueberwachung
            // -> alle Observer reagieren, genau wie bei einer Live-Messung
            for (Messwert m : ergebnis.getMesswerte()) {
                verarbeiteUndZeige(m);
            }
            view.zeigeMeldung(ergebnis.getMesswerte().size() + " Messwerte geladen, "
                    + ergebnis.getFehler().size() + " Zeilen fehlerhaft.");
        } catch (NoSuchFileException e) {
            view.zeigeFehler("Datei nicht gefunden: " + datei);
        } catch (IOException e) {
            view.zeigeFehler("Datei konnte nicht gelesen werden: " + e.getMessage());
        }
    }

    private void messwerteSpeichern() {
        if (historie.getAnzahl() == 0) {
            view.zeigeMeldung("Noch keine Messwerte vorhanden - nichts zu speichern.");
            return;
        }
        String datei = view.leseEingabeMitVorschlag("Datei", STANDARD_SPEICHERDATEI);
        try {
            messwertDatei.speichern(Path.of(datei), historie.getMesswerte());
            view.zeigeMeldung(historie.getAnzahl() + " Messwerte gespeichert in " + datei);
        } catch (IOException e) {
            view.zeigeFehler("Speichern fehlgeschlagen: " + e.getMessage());
        }
    }

    private void umschalten(MaschinenObserver observer, String name) {
        if (ueberwachung.istAngemeldet(observer)) {
            ueberwachung.abmelden(observer);
            view.zeigeMeldung(name + " abgemeldet.");
        } else {
            ueberwachung.anmelden(observer);
            view.zeigeMeldung(name + " angemeldet.");
        }
    }

    // ---------------- Hilfsmethoden ----------------

    /**
     * Gibt den Messwert an das Model weiter und zeigt danach nur die
     * Ereignisse an, die dabei NEU entstanden sind (Alarme, Abweisungen).
     */
    private void verarbeiteUndZeige(Messwert messwert) {
        int vorher = protokoll.getAnzahl();
        ueberwachung.verarbeiteMesswert(messwert);
        List<Ereignis> neu = protokoll.getEreignisseAb(vorher);
        view.zeigeEreignisse(neu);
    }

    /** Aktuelle Zeit ohne Nachkommasekunden (passt so in die CSV-Datei). */
    private LocalDateTime jetzt() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    private void warten(long millisekunden) {
        try {
            Thread.sleep(millisekunden);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
