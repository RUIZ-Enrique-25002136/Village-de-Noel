package Village.Character.Exceptions;

/**
 * Exception levée lorsqu'une action est incompatible avec l'état de travail d'un personnage.
 */
public class CharacterWorkingException extends Exception {
    private static final long serialVersionUID = 1L;
    /**
     * Construit l'exception avec le message descriptif.
     *
     * @param message le détail de l'erreur
     */
    public CharacterWorkingException(String message) {
        super(message);
    }
}
