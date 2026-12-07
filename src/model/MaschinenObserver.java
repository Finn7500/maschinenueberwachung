package model;

/**
 * OBSERVER-PATTERN – Rolle: Observer (das Interface).
 *
 * Der "Vertrag": Wer über neue Messwerte informiert werden will,
 * muss diese eine Methode anbieten. Die Ueberwachung (Subject) kennt
 * NUR dieses Interface – nicht AnzeigeObserver, nicht AlarmObserver.
 * Deshalb kann man neue Observer ergänzen, ohne die Ueberwachung zu ändern.
 */
public interface MaschinenObserver {

    void aktualisiere(Maschine maschine, Messwert messwert);
}
