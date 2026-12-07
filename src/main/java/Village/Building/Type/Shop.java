package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Capacities.Entertainable;
import Village.Character.Character;
import Village.Character.Creature;
import Village.Character.Humanoid;
import Village.exceptions.VillageException;

/**
 * Toy shop serving as an entertainment venue.
 * Closed by default and forbidden to creatures.
 */
public class Shop extends Building {
    public Shop(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        super(name, area, capacity, cleanliness, open);
    }

    @Override
    public boolean canAdmit(Character c) {
        if (c == null || !c.isAlive() || c instanceof Creature) {
            return false;
        }
        return c instanceof Entertainable || c instanceof Humanoid;
    }

    @Override
    public void performActivities() throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        for (Character c : occupants) {
            c.activate();
            if (c instanceof Entertainable entertainable) {
                entertainable.haveFun();
            } else {
                c.increaseMagic(5);
            }
        }
        deteriorateCleanliness(1);
    }
}
