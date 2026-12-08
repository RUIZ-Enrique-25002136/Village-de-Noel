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

    public Playground(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, int dirtRate) {
        super(name, area, capacity, cleanliness, open);
        if (dirtRate < 1) {
            throw new IllegalArgumentException("Dirt rate must be at least 1");
        }
        this.dirtRate = dirtRate;
    }

    public Playground(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        this(name, area, capacity, cleanliness, open, DEFAULT_DIRT_RATE);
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
        if (!open || occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires frequent maintenance before further use");
        }
        boolean participated = false;
        for (Character c : occupants) {
            if (!c.isAlive() || (c instanceof Humanoid h && h.isWorking())) {
                continue;
            }
            c.activate();
            if (c instanceof Entertainable entertainable) {
                entertainable.haveFun();
            } else if (c instanceof FantasticBeing fantasticBeing) {
                fantasticBeing.actFantastically();
            } else {
                c.increaseMagic(5);
            }
            participated = true;
        }
        if (participated) {
            deteriorateCleanliness(dirtRate);
        }
    }
}
