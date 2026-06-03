package hu.unideb.inf.studytrackerapp.model;

/**
 * Exception, amit arra használunk, ha negatív percet adunk meg a kódban.
 */
public class NegativeTimeException extends Exception {

    public NegativeTimeException(String message) {
        super(message);
    }

    public NegativeTimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
