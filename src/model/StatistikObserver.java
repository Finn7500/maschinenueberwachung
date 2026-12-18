package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * OBSERVER-PATTERN – Rolle: konkreter Observer (der vierte).
 *
 * Führt für jede Maschine eine Temperatur-Statistik (Minimum, Maximum, Durchschnitt).
 *
 * Nachträglich als Erweiterung dazugekommen: Dafür wurde nur diese Klasse
 * geschrieben und in Main angemeldet. Die Ueberwachung (Subject) blieb unverändert.
 */
public class StatistikObserver implements MaschinenObserver {

    // Maschinen-ID -> Statistik dieser Maschine
    private final Map<String, TemperaturStatistik> statistiken = new LinkedHashMap<>();

    @Override
    public void aktualisiere(Maschine maschine, Messwert messwert) {
        TemperaturStatistik statistik = statistiken.get(maschine.getId());
        if (statistik == null) {                 // erste Messung dieser Maschine
            statistik = new TemperaturStatistik();
            statistiken.put(maschine.getId(), statistik);
        }
        statistik.hinzufuegen(messwert.getTemperaturC());
    }

    /** Statistik einer Maschine, oder null, wenn es noch keine Messwerte gibt. */
    public TemperaturStatistik getStatistik(String maschinenId) {
        return statistiken.get(maschinenId);
    }

    /** Alle Statistiken, nur lesbar (Kapselung). */
    public Map<String, TemperaturStatistik> getStatistiken() {
        return Collections.unmodifiableMap(statistiken);
    }
}
