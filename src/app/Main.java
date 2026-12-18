package app;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import controller.UeberwachungsController;
import model.AlarmObserver;
import model.Ereignisprotokoll;
import model.Maschine;
import model.MesswertHistorie;
import model.Simulator;
import model.StatistikObserver;
import model.Ueberwachung;
import persistence.MaschinenCsvDatei;
import persistence.MesswertCsvDatei;
import view.AnzeigeObserver;
import view.KonsolenView;

/**
 * COMPOSITION ROOT: Hier werden alle Objekte erzeugt und verbunden.
 * Main enthält keine Logik – nur "wer bekommt wen".
 *
 * Wichtig: Das Programm im Projektordner starten (Eclipse macht das automatisch),
 * damit der relative Pfad "daten/..." stimmt.
 */
public class Main {

    private static final Path MASCHINEN_DATEI = Path.of("daten", "maschinen.csv");

    public static void main(String[] args) {
        KonsolenView view = new KonsolenView();

        // 1) Model
        Ereignisprotokoll protokoll = new Ereignisprotokoll();
        Ueberwachung ueberwachung = new Ueberwachung(protokoll);

        // 2) Maschinen-Stammdaten laden (Persistenz)
        try {
            List<Maschine> maschinen = new MaschinenCsvDatei().laden(MASCHINEN_DATEI);
            for (Maschine m : maschinen) {
                ueberwachung.maschineHinzufuegen(m);
            }
            view.zeigeMeldung(maschinen.size() + " Maschinen geladen aus " + MASCHINEN_DATEI);
        } catch (IOException e) {
            view.zeigeFehler("Maschinen konnten nicht geladen werden: " + e.getMessage());
            view.zeigeFehler("Programm wird beendet. Arbeitsverzeichnis = Projektordner?");
            return;
        }

        // 3) Observer erzeugen und beim Subject anmelden
        AnzeigeObserver anzeigeObserver = new AnzeigeObserver(view);
        AlarmObserver alarmObserver = new AlarmObserver(protokoll);
        MesswertHistorie historie = new MesswertHistorie();
        ueberwachung.anmelden(anzeigeObserver);
        ueberwachung.anmelden(alarmObserver);
        ueberwachung.anmelden(historie);

        // Erweiterung: vierter Observer – an der Ueberwachung musste dafür nichts geändert werden
        StatistikObserver statistikObserver = new StatistikObserver();
        ueberwachung.anmelden(statistikObserver);

        // 4) Controller bekommt alles und startet
        UeberwachungsController controller = new UeberwachungsController(
                ueberwachung, protokoll, historie, new Simulator(), new MesswertCsvDatei(),
                view, alarmObserver, anzeigeObserver, statistikObserver);
        controller.start();
    }
}
