package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.exceptions.InsufficientFoodException;
import Village.exceptions.MaintenanceException;
import Village.exceptions.UnauthorizedException;
import Village.exceptions.VillageException;

import java.util.ArrayList;
import java.util.List;

public class Confectionery extends Building {
    private Food defaultFood;
    private Reserve reserve;

    public Confectionery(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Food defaultFood) {
        this(name, area, capacity, cleanliness, open, defaultFood, null);
    }

    public Confectionery(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Food defaultFood, Reserve reserve) {
        super(name, area, capacity, cleanliness, open);
        this.defaultFood = defaultFood != null ? defaultFood : Food.COOKIE;
        this.reserve = reserve;
    }

    public Food getDefaultFood() {
        return defaultFood;
    }

    public void setDefaultFood(Food defaultFood) {
        if (defaultFood == null) {
            throw new IllegalArgumentException("Default food cannot be null");
        }
        this.defaultFood = defaultFood;
    }

    public Reserve getReserve() {
        return reserve;
    }

    public void setReserve(Reserve reserve) {
        this.reserve = reserve;
    }

    @Override
    public boolean canAdmit(Character c) {
        return c != null && c.isAlive();
    }

    public void serve(Character character, Food food) throws VillageException {
        if (!open) {
            throw new UnauthorizedException(name + " is closed");
        }
        if (character == null || !occupants.contains(character)) {
            throw new UnauthorizedException("Character must be inside " + name + " to eat");
        }
        if (!character.isAlive()) {
            throw new UnauthorizedException(character.getName() + " is not alive");
        }
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before serving");
        }
        character.eatFood(food);
        deteriorateCleanliness(1);
    }

    public void feedOccupants(Food food) throws VillageException {
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (!open) {
            throw new UnauthorizedException(name + " is closed");
        }
        if (occupants.isEmpty()) {
            return;
        }
        boolean hasAlive = occupants.stream().anyMatch(Character::isAlive);
        if (!hasAlive) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before serving");
        }
        for (Character c : occupants) {
            if (c.isAlive()) {
                c.eatFood(food);
            }
        }
        deteriorateCleanliness(1);
    }

    public void feedOccupants(Reserve reserve, Food food) throws VillageException {
        if (reserve == null) {
            throw new UnauthorizedException("Reserve cannot be null");
        }
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (!open) {
            throw new UnauthorizedException(name + " is closed");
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
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before serving");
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
        if (!open || occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before serving");
        }
        if (reserve != null) {
            feedOccupants(reserve, defaultFood);
        } else {
            feedOccupants(defaultFood);
        }
    }
}
