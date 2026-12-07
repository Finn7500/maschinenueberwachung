package app;

import controller.UeberwachungsController;
import model.AlarmObserver;
import model.Ereignisprotokoll;
import model.Maschine;
import model.Ueberwachung;
import view.AnzeigeObserver;
import view.KonsolenView;

/**
 * COMPOSITION ROOT: Hier werden alle Objekte erzeugt und verbunden.
 * Main enthält keine Logik – nur "wer bekommt wen".
 */
public class Main {

    public static void main(String[] args) {
        // 1) Model
        Ereignisprotokoll protokoll = new Ereignisprotokoll();
        Ueberwachung ueberwachung = new Ueberwachung(protokoll);

        // TODO Meilenstein 11-13: Maschinen aus daten/maschinen.json laden statt fest einzutragen
        ueberwachung.maschineHinzufuegen(new Maschine("M01", "Drehmaschine", 80, 3000));
        ueberwachung.maschineHinzufuegen(new Maschine("M02", "Fraesmaschine", 75, 6000));
        ueberwachung.maschineHinzufuegen(new Maschine("M03", "Bohrmaschine", 70, 2500));

        // 2) View
        KonsolenView view = new KonsolenView();

        // 3) Observer erzeugen und beim Subject anmelden
        AlarmObserver alarmObserver = new AlarmObserver(protokoll);
        AnzeigeObserver anzeigeObserver = new AnzeigeObserver(view);
        ueberwachung.anmelden(anzeigeObserver);
        ueberwachung.anmelden(alarmObserver);

        // 4) Controller bekommt alles und startet
        UeberwachungsController controller = new UeberwachungsController(
                ueberwachung, protokoll, view, alarmObserver, anzeigeObserver);
        controller.start();
    }
}
