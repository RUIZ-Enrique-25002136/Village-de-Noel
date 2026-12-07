package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Character.Creature;
import Village.Character.Types.ChristmasElf;
import Village.Character.Types.ChristmasFairy;
import Village.exceptions.MaintenanceException;
import Village.exceptions.VillageException;

public class Workshop extends Building {
    private static final int WORK_FATIGUE_COST = 10;

    public Workshop(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        super(name, area, capacity, cleanliness, open);
    }

    @Override
    public boolean canAdmit(Character c) {
        if (c == null || !c.isAlive() || c instanceof Creature) {
            return false;
        }
        return c instanceof ChristmasElf || c instanceof ChristmasFairy;
    }

    @Override
    public void performActivities() throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before further work");
        }
        boolean anyWorked = false;
        for (Character c : occupants) {
            if (!c.isAlive()) {
                continue;
            }
            if (c.getFatigue() >= 100) {
                if (c instanceof Worker worker && worker.isWorking()) {
                    worker.stopWorking();
                } else {
                    c.rest();
                }
                continue;
            }
            c.activate();
            if (c instanceof Worker worker) {
                worker.work();
            }
            c.increaseFatigue(WORK_FATIGUE_COST);
            anyWorked = true;
        }
        if (anyWorked) {
            deteriorateCleanliness(1);
        }
    }
}
