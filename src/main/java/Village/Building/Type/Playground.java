package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Capacities.Entertainable;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Character;
import Village.Character.Humanoid;
import Village.exceptions.MaintenanceException;
import Village.exceptions.VillageException;

public class Playground extends Building {
    public static final int DEFAULT_DIRT_RATE = 2;
    private final int dirtRate;

    private Playground(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, int dirtRate) {
        super(name, area, capacity, cleanliness, true);
        this.dirtRate = Math.max(1, dirtRate);
    }

    public int getDirtRate() {
        return dirtRate;
    }

    @Override
    public boolean canAdmit(Character c) {
        if (c == null || !c.isAlive()) {
            return false;
        }
        return c instanceof Entertainable || c instanceof FantasticBeing || c instanceof Humanoid;
    }

    @Override
    public void performActivities() throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires frequent maintenance before further use");
        }
        for (Character c : occupants) {
            c.activate();
            if (c instanceof Entertainable entertainable) {
                entertainable.haveFun();
            }
            if (c instanceof FantasticBeing fantasticBeing) {
                fantasticBeing.actFantastically();
            }
            if (!(c instanceof Entertainable) && !(c instanceof FantasticBeing)) {
                c.increaseMagic(5);
            }
        }
        deteriorateCleanliness(dirtRate);
    }
}
