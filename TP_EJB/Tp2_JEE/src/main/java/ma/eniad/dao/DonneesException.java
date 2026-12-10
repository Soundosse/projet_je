package ma.eniad.dao;

// Exception non vérifiée : enveloppe les SQLException
public class DonneesException extends RuntimeException {
    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
