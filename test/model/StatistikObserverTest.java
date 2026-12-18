package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests für die Erweiterung StatistikObserver. */
class StatistikObserverTest {

    private static final LocalDateTime ZEIT = LocalDateTime.of(2026, 11, 17, 8, 0, 0);

    private Ueberwachung ueberwachung;
    private StatistikObserver statistik;

    @BeforeEach
    void aufbauen() {
        ueberwachung = new Ueberwachung(new Ereignisprotokoll());
        ueberwachung.maschineHinzufuegen(new Maschine("M01", "Drehmaschine", 80, 3000));
        ueberwachung.maschineHinzufuegen(new Maschine("M02", "Fraesmaschine", 75, 6000));
        statistik = new StatistikObserver();
        ueberwachung.anmelden(statistik);
    }

    @Test
    @DisplayName("Minimum, Maximum und Durchschnitt werden pro Maschine berechnet")
    void berechnetMinMaxDurchschnitt() {
        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M01", 60, 1000, Status.LAEUFT));
        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M01", 85, 1400, Status.LAEUFT));
        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M01", 70, 1200, Status.LAEUFT));

        TemperaturStatistik s = statistik.getStatistik("M01");
        assertEquals(3, s.getAnzahl());
        assertEquals(60.0, s.getMinimum());
        assertEquals(85.0, s.getMaximum());
        assertEquals(71.666, s.getDurchschnitt(), 0.001);
    }

    @Test
    @DisplayName("Maschinen ohne Messwert und abgewiesene Datensätze erscheinen nicht in der Statistik")
    void nurAngenommeneWerteZaehlen() {
        ueberwachung.verarbeiteMesswert(new Messwert(ZEIT, "M99", 40, 800, Status.LAEUFT));

        assertNull(statistik.getStatistik("M99"));
        assertNull(statistik.getStatistik("M02"));
        assertEquals(0, statistik.getStatistiken().size());
    }
}
