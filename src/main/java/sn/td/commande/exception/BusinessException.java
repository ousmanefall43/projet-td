package sn.td.commande.exception;

/** Règle métier non respectée : renvoie une réponse 409 (conflit). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
