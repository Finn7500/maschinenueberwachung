package model;

/**
 * Betriebsstatus einer Maschine.
 * Ein enum ist ein Typ mit einer festen Liste erlaubter Werte –
 * "LAUFT" (Tippfehler) kann es dadurch gar nicht geben.
 */
public enum Status {
    LAEUFT,
    STOPP;

    /**
     * Wandelt Text (z. B. "laeuft" aus der CSV oder der Tastatur) in einen Status um.
     * Groß-/Kleinschreibung ist egal. Unbekannter Text -> verständliche Fehlermeldung.
     */
    public static Status vonText(String text) {
        for (Status s : values()) {
            if (s.name().equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unbekannter Status \"" + text.trim() + "\" (erlaubt: LAEUFT, STOPP)");
    }
}
