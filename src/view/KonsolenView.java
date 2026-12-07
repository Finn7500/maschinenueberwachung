package view;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import model.Ereignis;
import model.Maschine;
import model.Messwert;

/**
 * VIEW: Die EINZIGE Klasse mit System.out und Scanner.
 * Keine Fachlogik hier – nur anzeigen und Eingaben einlesen.
 * Würde man auf eine GUI umsteigen, ersetzt man nur diese Klasse (+ AnzeigeObserver).
 */
public class KonsolenView {

    private static final DateTimeFormatter ZEIT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private final Scanner scanner = new Scanner(System.in);

    public void zeigeMenue(boolean alarmAktiv, boolean anzeigeAktiv) {
        System.out.println();
        System.out.println("===== Maschinenüberwachung =====");
        System.out.println("1) Aktuelle Werte anzeigen");
        System.out.println("2) Messwert eingeben");
        System.out.println("3) Ereignisprotokoll anzeigen");
        System.out.println("4) Alarm-Observer "   + (alarmAktiv   ? "abmelden" : "anmelden"));
        System.out.println("5) Anzeige-Observer " + (anzeigeAktiv ? "abmelden" : "anmelden"));
        System.out.println("0) Beenden");
    }

    public String leseEingabe(String frage) {
        System.out.print(frage + ": ");
        return scanner.nextLine().trim();
    }

    public void zeigeMaschinen(List<Maschine> maschinen) {
        System.out.println();
        System.out.printf("%-4s %-15s %10s %12s %-8s%n", "ID", "Name", "Temp °C", "Drehzahl", "Status");
        for (Maschine m : maschinen) {
            Messwert w = m.getAktuellerMesswert();
            if (w == null) {
                System.out.printf("%-4s %-15s %10s %12s %-8s%n", m.getId(), m.getName(), "-", "-", "-");
            } else {
                System.out.printf("%-4s %-15s %10.1f %12d %-8s%n", m.getId(), m.getName(),
                        w.getTemperaturC(), w.getDrehzahlUMin(), w.getStatus());
            }
        }
    }

    public void zeigeMesswert(Maschine maschine, Messwert w) {
        System.out.printf("[Anzeige] %s %s (%s): %.1f °C, %d U/min, %s%n",
                w.getZeitpunkt().format(ZEIT), maschine.getId(), maschine.getName(),
                w.getTemperaturC(), w.getDrehzahlUMin(), w.getStatus());
    }

    public void zeigeEreignisse(List<Ereignis> ereignisse) {
        if (ereignisse.isEmpty()) {
            System.out.println("(keine Ereignisse)");
            return;
        }
        for (Ereignis e : ereignisse) {
            System.out.println("[Ereignis] " + e.getZeitpunkt().format(ZEIT) + "  " + e.getBeschreibung());
        }
    }

    public void zeigeMeldung(String text) {
        System.out.println(text);
    }

    public void zeigeFehler(String text) {
        System.out.println("FEHLER: " + text);
    }
}
