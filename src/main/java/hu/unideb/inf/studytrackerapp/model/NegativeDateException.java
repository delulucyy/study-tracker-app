package hu.unideb.inf.studytrackerapp.model;

/**
 * Exception, amit arra használunk, hogy az érvénytelenül megadott dátumot jelezzük.
 */
public class NegativeDateException extends Exception {

    public NegativeDateException(String message) {
        super(message);
    }


    public NegativeDateException(String message, Throwable cause) {
        super(message, cause);
    }
}
