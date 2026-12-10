package Village.Building.Exceptions;

import Village.Character.Attributes.Food;
import Village.Exceptions.VillageException;

/**
 * Exception levée lorsque le stock d'un aliment est insuffisant pour satisfaire
 * une demande de consommation.
 */
public class InsufficientFoodException extends VillageException {
    private static final long serialVersionUID = 1L;
    /**
     * Construit l'exception pour le type de nourriture manquant.
     *
     * @param food l'aliment insuffisant (peut être {@code null})
     */
    public InsufficientFoodException(Food food) {
        super("Insufficient food: " + (food != null ? food.name() : "unknown"));
    }
}
