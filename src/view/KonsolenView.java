package view;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import model.Ereignis;
import model.Maschine;
import model.Messwert;
import model.TemperaturStatistik;

/**
 * VIEW: Die EINZIGE Klasse mit System.out und Scanner.
 * Keine Fachlogik hier – nur anzeigen und Eingaben einlesen.
 * Würde man auf eine GUI umsteigen, ersetzt man nur das Package view.
 */
public class KonsolenView {

    private static final DateTimeFormatter ZEIT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private final Scanner scanner = new Scanner(System.in);

    // ---------------- Menü und Eingabe ----------------

    public void zeigeMenue(boolean alarmAktiv, boolean anzeigeAktiv) {
        System.out.println();
        System.out.println("========== Maschinenüberwachung ==========");
        System.out.println(" 1) Aktuelle Werte anzeigen");
        System.out.println(" 2) Messwert manuell eingeben");
        System.out.println(" 3) Simulation starten (zeitgesteuert)");
        System.out.println(" 4) Messwerte aus CSV laden");
        System.out.println(" 5) Messwerte in CSV speichern");
        System.out.println(" 6) Ereignisprotokoll anzeigen");
        System.out.println(" 7) Alarm-Observer "   + (alarmAktiv   ? "abmelden  [aktiv]" : "anmelden  [aus]"));
        System.out.println(" 8) Anzeige-Observer " + (anzeigeAktiv ? "abmelden  [aktiv]" : "anmelden  [aus]"));
        System.out.println(" 9) Temperatur-Statistik anzeigen");
        System.out.println(" 0) Beenden");
    }

    public String leseEingabe(String frage) {
        System.out.print(frage + ": ");
        if (!scanner.hasNextLine()) {
            return "0";                 // Eingabe beendet (z. B. Strg+D) -> wie "Beenden"
        }
        return scanner.nextLine().trim();
    }

    /** Liest eine Eingabe; bei leerer Eingabe (nur Enter) wird der Vorschlag genommen. */
    public String leseEingabeMitVorschlag(String frage, String vorschlag) {
        String eingabe = leseEingabe(frage + " [Enter = " + vorschlag + "]");
        return eingabe.isEmpty() ? vorschlag : eingabe;
    }

    // ---------------- Ausgaben ----------------

    public void zeigeMaschinen(List<Maschine> maschinen) {
        System.out.println();
        System.out.printf("%-4s %-14s %9s %9s %10s %10s  %-7s%n",
                "ID", "Name", "Temp °C", "max °C", "U/min", "max U/min", "Status");
        System.out.println("-".repeat(72));
        for (Maschine m : maschinen) {
            Messwert w = m.getAktuellerMesswert();
            if (w == null) {
                System.out.printf("%-4s %-14s %9s %9.1f %10s %10d  %-7s%n", m.getId(), m.getName(),
                        "-", m.getMaxTemperaturC(), "-", m.getMaxDrehzahlUMin(), "-");
            } else {
                System.out.printf("%-4s %-14s %9.1f %9.1f %10d %10d  %-7s%n", m.getId(), m.getName(),
                        w.getTemperaturC(), m.getMaxTemperaturC(),
                        w.getDrehzahlUMin(), m.getMaxDrehzahlUMin(), w.getStatus());
            }
        }
    }

    public void zeigeMesswert(Maschine maschine, Messwert w) {
        System.out.printf("[Anzeige]  %s  %s %-14s %6.1f °C %6d U/min  %s%n",
                w.getZeitpunkt().format(ZEIT), maschine.getId(), maschine.getName(),
                w.getTemperaturC(), w.getDrehzahlUMin(), w.getStatus());
    }

    public void zeigeEreignisse(List<Ereignis> ereignisse) {
        for (Ereignis e : ereignisse) {
            System.out.println("[Ereignis] " + e.getZeitpunkt().format(ZEIT) + "  " + e.getBeschreibung());
        }
    }

    public void zeigeProtokoll(List<Ereignis> ereignisse) {
        System.out.println();
        System.out.println("---------- Ereignisprotokoll (" + ereignisse.size() + ") ----------");
        if (ereignisse.isEmpty()) {
            System.out.println("(keine Ereignisse)");
        }
        zeigeEreignisse(ereignisse);
    }

    public void zeigeWarnungen(List<String> warnungen) {
        for (String w : warnungen) {
            System.out.println("[Warnung]  " + w);
        }
    }

    public void zeigeStatistik(List<Maschine> maschinen, Map<String, TemperaturStatistik> statistiken) {
        System.out.println();
        System.out.printf("%-4s %-14s %7s %9s %9s %13s%n", "ID", "Name", "Werte", "min °C", "max °C", "Schnitt °C");
        System.out.println("-".repeat(62));
        for (Maschine m : maschinen) {
            TemperaturStatistik s = statistiken.get(m.getId());
            if (s == null) {
                System.out.printf("%-4s %-14s %7d %9s %9s %13s%n", m.getId(), m.getName(), 0, "-", "-", "-");
            } else {
                System.out.printf("%-4s %-14s %7d %9.1f %9.1f %13.1f%n", m.getId(), m.getName(),
                        s.getAnzahl(), s.getMinimum(), s.getMaximum(), s.getDurchschnitt());
            }
        }
    }

    public void zeigeMeldung(String text) {
        System.out.println(text);
    }

    public void zeigeFehler(String text) {
        System.out.println("FEHLER: " + text);
    }
}
