package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Character;
import Village.exceptions.VillageException;

public class School extends Building {
    public School(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        super(name, area, capacity, cleanliness, open);
    }

    @Override
    public boolean canAdmit(Character c) {
        return c != null && c.isAlive() && c instanceof FantasticBeing;
    }

    @Override
    public void performActivities() throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        for (Character c : occupants) {
            c.activate();
            if (c instanceof FantasticBeing fantasticBeing) {
                fantasticBeing.actFantastically();
            }
        }
        deteriorateCleanliness(1);
    }
}
