package Village.Building.Exceptions;

import Village.Exceptions.VillageException;

/**
 * Exception levée lorsqu'une action ou une admission dans un bâtiment est refusée
 * en raison de règles d'accès ou d'arguments invalides.
 */
public class UnauthorizedException extends VillageException {
    private static final long serialVersionUID = 1L;
    /**
     * Construit l'exception avec le motif du refus.
     *
     * @param reason la raison pour laquelle l'opération n'est pas autorisée
     */
    public UnauthorizedException(String reason) {
        super(reason);
    }
}
