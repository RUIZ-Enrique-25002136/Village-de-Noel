package Village.exceptions;

import Village.Character.Attributes.Food;

public class InsufficientFoodException extends VillageException {
    public InsufficientFoodException(Food food) {
        super("Insufficient food: " + (food != null ? food.name() : "unknown"));
    }
}
