package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.exceptions.InsufficientFoodException;
import Village.exceptions.UnauthorizedException;
import Village.exceptions.VillageException;

import java.util.ArrayList;
import java.util.List;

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
        if (!character.isAlive()) {
            throw new UnauthorizedException(character.getName() + " is not alive");
        }
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        character.eatFood(food);
        deteriorateCleanliness(1);
    }

    public void feedOccupants(Food food) throws VillageException {
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (occupants.isEmpty()) {
            return;
        }
        boolean fed = false;
        for (Character c : occupants) {
            if (c.isAlive()) {
                c.eatFood(food);
                fed = true;
            }
        }
        if (fed) {
            deteriorateCleanliness(1);
        }
    }

    public void feedOccupants(Reserve reserve, Food food) throws VillageException {
        if (reserve == null) {
            throw new UnauthorizedException("Reserve cannot be null");
        }
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        List<Character> aliveOccupants = new ArrayList<>();
        for (Character c : occupants) {
            if (c.isAlive()) {
                aliveOccupants.add(c);
            }
        }
        if (aliveOccupants.isEmpty()) {
            return;
        }
        if (!reserve.hasFood(food, aliveOccupants.size())) {
            throw new InsufficientFoodException(food);
        }
        reserve.consumeFood(food, aliveOccupants.size());
        for (Character c : aliveOccupants) {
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
