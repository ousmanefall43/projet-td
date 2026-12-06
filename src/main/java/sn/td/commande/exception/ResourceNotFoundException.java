package sn.td.commande.exception;

/** Renvoie une réponse 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " introuvable (id = " + id + ")");
    }
}
