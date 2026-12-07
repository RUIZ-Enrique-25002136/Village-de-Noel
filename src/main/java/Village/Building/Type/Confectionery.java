package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.exceptions.UnauthorizedException;
import Village.exceptions.VillageException;

public class Confectionery extends Building {
    private Food defaultFood;

    public Confectionery(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Food defaultFood) {
        super(name, area, capacity, cleanliness, open);
        this.defaultFood = defaultFood != null ? defaultFood : Food.COOKIE;
    }

    public Food getDefaultFood() {
        return defaultFood;
    }

    public void setDefaultFood(Food defaultFood) {
        if (defaultFood != null) {
            this.defaultFood = defaultFood;
        }
    }

    @Override
    public boolean canAdmit(Character c) {
        return c != null && c.isAlive();
    }

    public void serve(Character character, Food food) throws VillageException {
        if (character == null || !occupants.contains(character)) {
            throw new UnauthorizedException("Character must be inside " + name + " to eat");
        }
        character.eatFood(food);
    }

    public void feedOccupants(Food food) throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        for (Character c : occupants) {
            c.eatFood(food);
        }
        deteriorateCleanliness(1);
    }

    public void feedOccupants(Reserve reserve, Food food) throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        for (Character c : occupants) {
            reserve.consumeFood(food, 1);
            c.eatFood(food);
        }
        deteriorateCleanliness(1);
    }

    @Override
    public void performActivities() throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        feedOccupants(defaultFood);
    }
}
