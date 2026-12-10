package ma.eniad.service;

import jakarta.ejb.ApplicationException;

/** Refus métier : arrive intacte à l'appelant ET annule la transaction. */
@ApplicationException(rollback = true)
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}