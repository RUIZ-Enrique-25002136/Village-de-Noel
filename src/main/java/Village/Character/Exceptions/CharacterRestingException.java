package Village.Character.Exceptions;

/**
 * Exception levée lorsqu'une action est incompatible avec l'état de repos d'un personnage.
 */
public class CharacterRestingException extends Exception {
    private static final long serialVersionUID = 1L;
    /**
     * Construit l'exception avec le message descriptif.
     *
     * @param message le détail de l'erreur
     */
    public CharacterRestingException(String message){
        super(message);
    }
}
