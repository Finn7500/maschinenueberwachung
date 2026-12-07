package view;

import model.Maschine;
import model.MaschinenObserver;
import model.Messwert;

/**
 * OBSERVER-PATTERN – Rolle: konkreter Observer.
 *
 * Liegt in "view", weil er etwas ausgibt. Er implementiert aber das
 * Interface aus "model". Das ist erlaubt: View darf Model kennen,
 * Model kennt die View NICHT (Ueberwachung weiß nur "MaschinenObserver").
 */
public class AnzeigeObserver implements MaschinenObserver {

    private final KonsolenView view;

    public AnzeigeObserver(KonsolenView view) {
        this.view = view;
    }

    @Override
    public void aktualisiere(Maschine maschine, Messwert messwert) {
        view.zeigeMesswert(maschine, messwert);
    }
}
