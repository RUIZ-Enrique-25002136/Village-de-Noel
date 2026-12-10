package Village.Building.Exceptions;

import Village.Exceptions.VillageException;

/**
 * Exception levée lorsqu'un bâtiment a atteint sa capacité maximale d'accueil
 * ou de stockage.
 */
public class BuildingFullException extends VillageException {
    private static final long serialVersionUID = 1L;
    /**
     * Construit l'exception pour le bâtiment saturé indiqué.
     *
     * @param buildingName le nom du bâtiment plein
     */
    public BuildingFullException(String buildingName) {
        super("Building " + buildingName + " is full");
    }
}
