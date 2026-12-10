package Village.Character.Exceptions;

/**
 * Exception non vérifiée levée lorsqu'une action est tentée sur ou par
 * un personnage qui n'est plus en vie.
 */
public class NotAliveException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    /**
     * Construit l'exception avec le message d'erreur associé.
     *
     * @param message le détail de l'erreur
     */
    public NotAliveException(String message) {
        super(message);
    }
}
