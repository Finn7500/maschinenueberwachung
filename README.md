# Maschinenüberwachung

Konsolenanwendung in Java, die mehrere Maschinen überwacht. Die Maschinen liefern Messwerte
(Temperatur, Drehzahl, Betriebsstatus). Verschiedene Module reagieren unabhängig voneinander
auf jeden neuen Messwert: Eine Anzeige gibt ihn aus, ein Alarm-Modul prüft die Grenzwerte, eine
Historie merkt sich alle Werte zum Speichern.

Umgesetzt mit dem Entwurfsmuster **Observer**, einer **MVC-Architektur** und **CSV-Persistenz**.

Projekt 2 der OOP-Projektwerkstatt.

---

## Inhalt

1. [Startanleitung](#startanleitung)
2. [Bedienung](#bedienung)
3. [Architektur (MVC)](#architektur-mvc)
4. [Observer-Pattern](#observer-pattern)
5. [Persistenz](#persistenz)
6. [Fachliche Regeln und Entscheidungen](#fachliche-regeln-und-entscheidungen)
7. [Tests](#tests)
8. [UML-Klassendiagramm](#uml-klassendiagramm)
9. [Anforderungsübersicht](#anforderungsübersicht)
10. [Projektstruktur](#projektstruktur)

---

## Startanleitung

**Voraussetzung:** Java 17 oder neuer. Externe Bibliotheken braucht das Programm nicht, nur für die Tests JUnit 5 (in Eclipse enthalten).

### In Eclipse

1. Repository klonen:
   ```
   git clone https://github.com/Finn7500/maschinenueberwachung.git
   ```
2. In Eclipse: *File → Import → General → Existing Projects into Workspace* und den geklonten Ordner auswählen.
3. `src/app/Main.java` → Rechtsklick → *Run As → Java Application*.
4. Die Bedienung läuft unten in der Konsole.

**Wichtig:** Das Programm liest `daten/maschinen.csv` relativ zum Arbeitsverzeichnis.
Eclipse startet automatisch im Projektordner, deshalb funktioniert es dort ohne Einstellungen.

### Über die Kommandozeile

Im Projektordner:

```
javac -d bin -sourcepath src src/app/Main.java
java -cp bin app.Main
```

### Tests ausführen

In Eclipse: Rechtsklick auf den Ordner `test` → *Run As → JUnit Test*.

---

## Bedienung

Nach dem Start werden die Maschinen aus `daten/maschinen.csv` geladen und das Menü erscheint:

| Nr. | Funktion | Beschreibung |
|---|---|---|
| 1 | Aktuelle Werte anzeigen | Tabelle aller Maschinen mit aktuellem Messwert und Grenzwerten |
| 2 | Messwert manuell eingeben | ID, Temperatur, Drehzahl und Status eintippen |
| 3 | Simulation starten | Zeitgesteuert: pro Sekunde ein zufälliger Messwert für jede Maschine |
| 4 | Messwerte aus CSV laden | Liest eine Messreihe ein und spielt sie durch die Überwachung ab |
| 5 | Messwerte in CSV speichern | Schreibt alle bisher angenommenen Messwerte in eine Datei |
| 6 | Ereignisprotokoll anzeigen | Alle Alarme und abgewiesenen Datensätze |
| 7 | Alarm-Observer an-/abmelden | Schaltet die Grenzwertprüfung zur Laufzeit ein oder aus |
| 8 | Anzeige-Observer an-/abmelden | Schaltet die Live-Ausgabe neuer Messwerte ein oder aus |
| 9 | Temperatur-Statistik anzeigen | Minimum, Maximum und Durchschnitt der Temperatur je Maschine |
| 0 | Beenden | |

### Kurze Demo (entspricht den vorgegebenen erwarteten Ergebnissen)

1. Menüpunkt **4**, Enter → `daten/messwerte.csv` wird geladen:
   - M01 bei 85 °C → **Temperaturalarm**
   - M02 bei 6500 U/min → **Drehzahlalarm**
   - M03 → kein Alarm
   - M99 → **unbekannte Maschine, Datensatz abgewiesen und protokolliert**
2. Menüpunkt **7** → Alarm-Observer abmelden, dann mit **2** einen Wert über dem Grenzwert eingeben → die Anzeige reagiert, es gibt aber keinen Alarm.
3. Menüpunkt **5** → speichern, Programm beenden, neu starten, mit **4** die Datei `daten/messwerte_gespeichert.csv` laden.
4. Menüpunkt **4** mit `daten/messwerte_fehlerhaft.csv` → zeigt die Fehlerbehandlung (kaputte Zeilen werden übersprungen und gemeldet).

---

## Architektur (MVC)

| Package | Rolle | Klassen | Darf nicht |
|---|---|---|---|
| `model` | Fachlogik, Regeln, Observer-Pattern | `Ueberwachung`, `MaschinenObserver`, `AlarmObserver`, `MesswertHistorie`, `Maschine`, `Messwert`, `Status`, `Ereignisprotokoll`, `Ereignis`, `Simulator`, `StatistikObserver`, `TemperaturStatistik` | Ein- oder Ausgabe (`System.out`, `Scanner`) |
| `view` | Darstellung und Eingabe | `KonsolenView`, `AnzeigeObserver` | Fachliche Entscheidungen treffen |
| `controller` | Koordination: Menüauswahl → Model aufrufen → View anzeigen lassen | `UeberwachungsController` | Fachregeln enthalten |
| `persistence` | Lesen und Schreiben der CSV-Dateien | `MaschinenCsvDatei`, `MesswertCsvDatei`, `LadeErgebnis` | Konsolenausgabe |
| `app` | Composition Root: erzeugt alle Objekte und verbindet sie | `Main` | Logik |

**Abhängigkeitsrichtung:** `view`, `controller` und `persistence` kennen das `model`,
aber das `model` kennt keines der anderen Packages.

**Prüffrage: Kann die Konsole durch eine GUI ersetzt werden, ohne die Fachklassen zu ändern?**
Ja. Man ersetzt `KonsolenView` und `AnzeigeObserver` durch GUI-Klassen und passt den Controller an.
Im Package `model` ändert sich keine Zeile, weil dort nirgends `System.out` oder `Scanner` vorkommt
und die `Ueberwachung` die Anzeige nur über das Interface `MaschinenObserver` kennt.

---

## Observer-Pattern

### Welches Problem löst es?

Wenn ein neuer Messwert eintrifft, sollen mehrere, voneinander unabhängige Module reagieren:
anzeigen, auf Grenzwerte prüfen, für das Speichern merken. Ohne Pattern müsste die Klasse,
die den Messwert annimmt, alle diese Module direkt kennen und aufrufen. Jedes neue Modul
würde eine Änderung an dieser zentralen Klasse bedeuten, und man könnte Module nicht zur
Laufzeit ein- und ausschalten.

Mit Observer kennt die zentrale Klasse nur noch eine **Liste von Beobachtern** und ein
**gemeinsames Interface**. Module melden sich an oder ab, die zentrale Klasse bleibt unverändert.

### Rollen im Code

| Rolle im Pattern | Klasse | Aufgabe |
|---|---|---|
| **Subject** | `model.Ueberwachung` | Hält die Liste der Observer (`anmelden`, `abmelden`) und benachrichtigt alle bei einem neuen Messwert (`benachrichtigeObserver`) |
| **Observer** (Interface) | `model.MaschinenObserver` | Vertrag mit genau einer Methode: `aktualisiere(Maschine, Messwert)` |
| **ConcreteObserver** | `model.AlarmObserver` | Prüft die Grenzwerte und trägt Alarme ins Ereignisprotokoll ein |
| **ConcreteObserver** | `model.MesswertHistorie` | Merkt sich jeden Messwert (Grundlage für das Speichern) |
| **ConcreteObserver** | `view.AnzeigeObserver` | Gibt jeden neuen Messwert über die `KonsolenView` aus |
| **ConcreteObserver** | `model.StatistikObserver` | Führt je Maschine Minimum, Maximum und Durchschnitt der Temperatur (Erweiterung) |

`AnzeigeObserver` liegt bewusst im Package `view`, weil er Ausgaben macht. Er implementiert
trotzdem das Interface aus `model`. Das ist erlaubt, weil die View das Model kennen darf, aber
nicht umgekehrt.

### Typischer Aufrufweg: M01 meldet 85 °C

```
Nutzer wählt "4" (CSV laden)
 └─ UeberwachungsController.messwerteLaden()
     └─ MesswertCsvDatei.laden()                  → Messwert(M01, 85 °C, 1400 U/min, LAEUFT)
     └─ UeberwachungsController.verarbeiteUndZeige(messwert)
         └─ Ueberwachung.verarbeiteMesswert(messwert)        ← Subject
             ├─ Maschine M01 suchen (unbekannt → abweisen, Ende)
             ├─ maschine.setAktuellerMesswert(messwert)
             └─ benachrichtigeObserver()
                 ├─ AnzeigeObserver.aktualisiere()  → KonsolenView.zeigeMesswert()
                 ├─ AlarmObserver.aktualisiere()    → Maschine.istTemperaturZuHoch() = true
                 │                                   → Ereignisprotokoll.eintragen("TEMPERATURALARM ...")
                 └─ MesswertHistorie.aktualisiere() → Messwert in Liste aufnehmen
         └─ KonsolenView.zeigeEreignisse(neue Ereignisse)   → Alarm erscheint in der Konsole
```

### Welche Erweiterungen werden dadurch leichter?

- **Neues Modul**, z. B. ein E-Mail-Alarm oder eine Statistik: neue Klasse, die `MaschinenObserver`
  implementiert, in `Main` mit `ueberwachung.anmelden(...)` registrieren. `Ueberwachung` bleibt unverändert.
  Genau so sind `MesswertHistorie` und später `StatistikObserver` dazugekommen: Für die Statistik wurden
  nur `StatistikObserver` und `TemperaturStatistik` neu geschrieben, ein Menüpunkt ergänzt und der Observer
  in `Main` angemeldet. `Ueberwachung` und die anderen Observer blieben unverändert.
- **ESP32 als Messquelle** (optionale Erweiterung): Eine neue Klasse empfängt die Werte des ESP32,
  baut daraus `Messwert`-Objekte und ruft `ueberwachung.verarbeiteMesswert(...)` auf, genau wie
  heute der Simulator oder das CSV-Laden. Die Observer-Schnittstelle bleibt dabei unverändert.

---

## Persistenz

**Entscheidung: CSV für Stammdaten und Messwerte.**

| Datei | Inhalt | Verhalten bei Fehlern |
|---|---|---|
| `daten/maschinen.csv` | Maschinen mit Grenzwerten (`id;name;max_temperatur_c;max_drehzahl_u_min`) | Laden bricht ab, das Programm startet nicht. Lieber gar nicht überwachen als mit falschen Grenzwerten. |
| `daten/messwerte.csv` | Vorgegebene Messreihe | Kaputte Zeilen werden übersprungen und mit Zeilennummer gemeldet, gültige Zeilen werden übernommen. |
| `daten/messwerte_gespeichert.csv` | Standard-Datei beim Speichern | – |

**Begründung:**
- Die vorgegebenen Messwerte waren bereits CSV, also das naheliegende Format.
- CSV lässt sich mit reinen Java-Bordmitteln (`Files.readAllLines`, `String.split`) lesen und schreiben.
  Für JSON hätte Java eine externe Bibliothek gebraucht, für SQLite einen Datenbanktreiber.
- Die Dateien sind mit jedem Editor oder Excel lesbar, das erleichtert die Kontrolle.
- **Ein einheitliches Format** im ganzen Projekt. Deshalb wurden die vorgegebenen Stammdaten aus
  `maschinen.json` mit identischem Inhalt nach `daten/maschinen.csv` übertragen.
  Die Originaldatei liegt unverändert in `docs/vorgaben/`.

**Format-Details:** Semikolon als Trenner, erste Zeile ist die Kopfzeile, Zeitpunkt im ISO-Format
`2026-11-17T08:01:00`, Dezimalpunkt (Komma wird beim Laden ebenfalls akzeptiert), Kodierung UTF-8.

---

## Fachliche Regeln und Entscheidungen

| Regel / Entscheidung | Begründung |
|---|---|
| Alarm erst, wenn der Wert **über** dem Grenzwert liegt (`>`). Genau 80 °C bei M01 ist noch kein Alarm. | Der Grenzwert ist als „max“ angegeben, also ist er selbst noch zulässig. |
| Temperatur und Drehzahl werden getrennt geprüft. Sind beide zu hoch, gibt es zwei Alarme. | Beide Ursachen sollen im Protokoll sichtbar sein. |
| Unbekannte Maschinen (z. B. M99) werden abgewiesen und protokolliert. Kein Observer erhält den Wert. | Laut Vorgabe; verhindert, dass ungültige Daten in Anzeige und Historie landen. |
| **Ein zentrales Subject** (`Ueberwachung`) statt eines Subjects pro Maschine. | Observer melden sich einmal für alle Maschinen an. Unbekannte IDs können an einer Stelle abgewiesen werden. |
| `Messwert` prüft seine Werte im Konstruktor: keine negative Drehzahl, Temperatur zwischen −50 und 500 °C, ID und Status vorhanden. | Ein ungültiger Messwert kann gar nicht erst entstehen. Unplausible Werte sind Messfehler, keine Alarme. |
| `Maschine.setAktuellerMesswert()` ist package-private. | Nur das Model darf den aktuellen Wert setzen, neue Werte laufen immer über `verarbeiteMesswert()`. |
| Getter für Listen liefern Kopien (`List.copyOf`). | Kapselung: Von außen kann niemand das Protokoll oder die Historie verändern. |
| Die Simulation erzeugt Werte zwischen 60 % und 115 % des Grenzwerts, in 15 % der Fälle steht die Maschine. | Realistisch, und es entstehen gelegentlich Alarme für die Demo. |

---

## Tests

18 JUnit-5-Tests in vier Klassen, ausführbar über *Run As → JUnit Test*.

| Testklasse | Was wird geprüft |
|---|---|
| `UeberwachungTest` (8) | Die vier vorgegebenen Fälle (M01 Temperaturalarm, M02 Drehzahlalarm, M03 kein Alarm, M99 abgewiesen); Grenzwert genau erreicht → kein Alarm; abgemeldeter Observer wird nicht mehr benachrichtigt, andere schon; Observer kann nicht doppelt angemeldet werden; angenommener Wert wird zum aktuellen Wert der Maschine |
| `MesswertTest` (4) | Fehlerfälle: negative Drehzahl, leere Maschinen-ID, unplausible Temperatur, unbekannter Status-Text |
| `MesswertCsvDateiTest` (4) | Speichern und Laden ergibt identische Werte; kaputte Zeilen werden übersprungen, gültige übernommen; vorgegebene `messwerte.csv` wird vollständig gelesen; fehlende Datei führt zu `IOException` |
| `StatistikObserverTest` (2) | Minimum, Maximum und Durchschnitt werden pro Maschine richtig berechnet; abgewiesene Datensätze und Maschinen ohne Messwert erscheinen nicht in der Statistik |

Für die Observer-Tests wird ein eigener Test-Observer (`ZaehlObserver`) verwendet, der nur mitzählt,
welche Messwerte er bekommt.

---

## UML-Klassendiagramm

![Klassendiagramm](docs/uml/klassendiagramm.png)

Dateien in `docs/uml/`:
- `klassendiagramm.drawio`: Original, erstellt mit [draw.io](https://app.diagrams.net) (*Datei → Öffnen von → Gerät*)
- `klassendiagramm.png` und `klassendiagramm.svg`: Export daraus (SVG ist verlustfrei zoombar)

**Zu den Versionen:** Es gibt eine Version des Diagramms, die dem finalen Code entspricht.
Wie sich der Entwurf entwickelt hat, zeigt die Git-Historie:

| Schritt | Änderung | Grund |
|---|---|---|
| Grundgerüst | Subject `Ueberwachung`, Interface, `AlarmObserver`, `AnzeigeObserver`, MVC-Packages | Kern des Patterns zuerst |
| Model erweitert | `MesswertHistorie` als dritter Observer, `Simulator`, Validierung in `Messwert`/`Maschine` | Speichern braucht eine Liste aller Werte; Simulation ist Pflicht; ungültige Werte abfangen |
| Persistenz | Neues Package `persistence`, Stammdaten von JSON nach CSV | Pflichtfunktion Speichern/Laden, einheitliches Format |
| Bedienoberfläche | Menüpunkte 3–8, `LadeErgebnis` für Fehlerzeilen | Alle Pflichtfunktionen bedienbar machen |
| Erweiterung Statistik | `StatistikObserver` und `TemperaturStatistik`, Menüpunkt 9 | Zeigt, dass ein neuer Observer ohne Änderung am Subject ergänzt werden kann |

---

## Anforderungsübersicht

### Pflichtfunktionen

| Anforderung | Status | Umsetzung |
|---|---|---|
| Mindestens drei Maschinen mit Temperatur, Drehzahl und Betriebsstatus | ✅ | `Maschine`, `Messwert`, `Status`; 3 Maschinen in `daten/maschinen.csv` |
| Simulierte Messwertänderungen, manuell oder zeitgesteuert | ✅ beides | Menü 2 (manuell), Menü 3 (zeitgesteuert, 1-Sekunden-Takt), Menü 4 (Messreihe abspielen) |
| Aktuelle Werte | ✅ | Menü 1 |
| Grenzwertalarm | ✅ | `AlarmObserver` |
| Ereignisprotokoll | ✅ | `Ereignisprotokoll`, Menü 6 |
| Beobachter können angemeldet und abgemeldet werden | ✅ | `Ueberwachung.anmelden/abmelden`, Menü 7 und 8 |
| Zusatz: Temperatur-Statistik als vierter Observer | ✅ | `StatistikObserver`, Menü 9 |
| Messwerte werden gespeichert und geladen | ✅ | `MesswertCsvDatei`, Menü 4 und 5 |
| Unbekannte Maschine (M99) abweisen und protokollieren | ✅ | `Ueberwachung.verarbeiteMesswert` |

### Technische Anforderungen

| Anforderung | Status |
|---|---|
| Package-Struktur (model, view, controller, persistence) | ✅ |
| MVC-Trennung, Fachlogik ohne Ein-/Ausgabe | ✅ |
| Observer als erkennbare Klassen-/Interface-Struktur | ✅ |
| UML-Klassendiagramm | ✅ `docs/uml/` |
| Persistenz über CSV, Entscheidung dokumentiert | ✅ |
| Git mit nachvollziehbaren Commits, README | ✅ |
| Konsolenoberfläche | ✅ |
| Optional: JUnit-Tests (mind. 5) | ✅ 18 Tests |
| Optional: Eingaben validieren, Fehler behandeln | ✅ |

### Offen / mögliche Erweiterungen

| Erweiterung | Status | Aufwand |
|---|---|---|
| ESP32 als Messquelle | ❌ offen | Neue Quellklasse, ruft `verarbeiteMesswert()` auf; Observer-Schnittstelle bleibt gleich |
| Ereignisprotokoll in Datei speichern | ❌ offen | Zweite CSV-Klasse analog zu `MesswertCsvDatei` |
| Grafische Oberfläche | ❌ offen | Nur `view` und Controller betroffen, `model` unverändert |

---

## Projektstruktur

```
maschinenueberwachung/
├── src/
│   ├── app/            Main (Composition Root)
│   ├── controller/     UeberwachungsController
│   ├── model/          Fachklassen und Observer-Pattern
│   ├── persistence/    CSV lesen und schreiben
│   └── view/           KonsolenView, AnzeigeObserver
├── test/
│   ├── model/          UeberwachungTest, MesswertTest, StatistikObserverTest
│   └── persistence/    MesswertCsvDateiTest
├── daten/              maschinen.csv, messwerte.csv, messwerte_fehlerhaft.csv
└── docs/
    ├── handout.pdf     Handout zur Präsentation
    ├── uml/            Klassendiagramm
    └── vorgaben/       Original-Vorgaben (maschinen.json, messwerte.csv, erwartete_ergebnisse.txt)
```
