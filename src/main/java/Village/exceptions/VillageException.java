package Village.exceptions;

/**
 * Exception vérifiée de base pour l'ensemble des erreurs métier du Village de Noël.
 */
public abstract class VillageException extends Exception {
    private static final long serialVersionUID = 1L;
    /**
     * Construit une nouvelle exception avec un message descriptif.
     *
     * @param message le détail de l'erreur survenue
     */
    public VillageException(String message) {
        super(message);
    }
}
