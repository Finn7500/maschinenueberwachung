package controller;

import java.time.LocalDateTime;

import model.AlarmObserver;
import model.Ereignisprotokoll;
import model.MaschinenObserver;
import model.Messwert;
import model.Status;
import model.Ueberwachung;
import view.AnzeigeObserver;
import view.KonsolenView;

/**
 * CONTROLLER: nimmt die Menüauswahl entgegen, ruft das Model auf
 * und sagt der View, was sie anzeigen soll. Trifft selbst keine
 * Fachentscheidungen (z. B. "ist das ein Alarm?" – das macht das Model).
 */
public class UeberwachungsController {

    private final Ueberwachung ueberwachung;
    private final Ereignisprotokoll protokoll;
    private final KonsolenView view;
    private final AlarmObserver alarmObserver;
    private final AnzeigeObserver anzeigeObserver;

    public UeberwachungsController(Ueberwachung ueberwachung, Ereignisprotokoll protokoll,
                                   KonsolenView view, AlarmObserver alarmObserver,
                                   AnzeigeObserver anzeigeObserver) {
        this.ueberwachung = ueberwachung;
        this.protokoll = protokoll;
        this.view = view;
        this.alarmObserver = alarmObserver;
        this.anzeigeObserver = anzeigeObserver;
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
                case "3" -> view.zeigeEreignisse(protokoll.getEreignisse());
                case "4" -> umschalten(alarmObserver, "Alarm-Observer");
                case "5" -> umschalten(anzeigeObserver, "Anzeige-Observer");
                case "0" -> laeuft = false;
                default  -> view.zeigeFehler("Unbekannte Auswahl: " + auswahl);
            }
        }
        view.zeigeMeldung("Programm beendet.");
    }

    private void messwertEingeben() {
        try {
            String id      = view.leseEingabe("Maschinen-ID (z. B. M01)").toUpperCase();
            double temp    = Double.parseDouble(view.leseEingabe("Temperatur in °C").replace(',', '.'));
            int drehzahl   = Integer.parseInt(view.leseEingabe("Drehzahl in U/min"));
            Status status  = Status.valueOf(view.leseEingabe("Status (LAEUFT/STOPP)").toUpperCase());

            Messwert messwert = new Messwert(LocalDateTime.now(), id, temp, drehzahl, status);

            // Merken, wie viele Ereignisse es vorher gab -> danach nur die neuen zeigen
            int vorher = protokoll.getAnzahl();
            ueberwachung.verarbeiteMesswert(messwert);
            view.zeigeEreignisse(protokoll.getEreignisseAb(vorher));

        } catch (NumberFormatException e) {
            view.zeigeFehler("Bitte eine gültige Zahl eingeben.");
        } catch (IllegalArgumentException e) {
            view.zeigeFehler("Status muss LAEUFT oder STOPP sein.");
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
}
