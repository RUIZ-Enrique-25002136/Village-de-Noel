package Village.Character.Exceptions;

import Village.Exceptions.VillageException;

/**
 * Exception levée lorsqu'une action est incompatible avec l'état de travail d'un personnage.
 */
<<<<<<< HEAD
public class CharacterWorkingException extends VillageException {
=======
public class CharacterWorkingException extends Exception {
    private static final long serialVersionUID = 1L;
>>>>>>> cfc9007 (refactor: revue de code, Javadoc complète et livraison format Eclipse)
    /**
     * Construit l'exception avec le message descriptif.
     *
     * @param message le détail de l'erreur
     */
    public CharacterWorkingException(String message) {
        super(message);
    }
}
