package Village.Character.Exceptions;

import Village.Exceptions.VillageException;

/**
 * Exception levée lorsqu'une action est incompatible avec l'état de repos d'un personnage.
 */
public class CharacterRestingException extends VillageException {
    /**
     * Construit l'exception avec le message descriptif.
     *
     * @param message le détail de l'erreur
     */
    public CharacterRestingException(String message){
        super(message);
    }
}
