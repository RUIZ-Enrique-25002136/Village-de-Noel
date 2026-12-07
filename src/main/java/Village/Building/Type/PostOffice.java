package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Character.Creature;
import Village.Character.Types.PostalElf;
import Village.exceptions.VillageException;

public class PostOffice extends Building {
    private static final int WORK_FATIGUE_COST = 10;

    public PostOffice(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        super(name, area, capacity, cleanliness, open);
    }

    @Override
    public boolean canAdmit(Character c) {
        if (c == null || !c.isAlive() || c instanceof Creature) {
            return false;
        }
        return c instanceof PostalElf;
    }

    @Override
    public void performActivities() throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        for (Character c : occupants) {
            c.activate();
            if (c instanceof Worker worker) {
                worker.work();
            }
            c.increaseFatigue(WORK_FATIGUE_COST);
        }
        deteriorateCleanliness(1);
    }
}
