package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fehlerfälle: Ungültige Werte dürfen gar nicht erst als Messwert entstehen. */
class MesswertTest {

    private static final LocalDateTime ZEIT = LocalDateTime.of(2026, 11, 17, 8, 0, 0);

    @Test
    @DisplayName("Negative Drehzahl wird abgelehnt")
    void negativeDrehzahlWirftException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Messwert(ZEIT, "M01", 60, -1, Status.LAEUFT));
    }

    @Test
    @DisplayName("Fehlende Maschinen-ID wird abgelehnt")
    void leereIdWirftException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Messwert(ZEIT, " ", 60, 1000, Status.LAEUFT));
    }

    @Test
    @DisplayName("Unplausible Temperatur (Sensorfehler) wird abgelehnt")
    void unplausibleTemperaturWirftException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Messwert(ZEIT, "M01", 9999, 1000, Status.LAEUFT));
    }

    @Test
    @DisplayName("Status-Text wird unabhängig von Groß-/Kleinschreibung erkannt")
    void statusVonText() {
        assertEquals(Status.LAEUFT, Status.vonText("laeuft"));
        assertThrows(IllegalArgumentException.class, () -> Status.vonText("KAPUTT"));
    }
}
