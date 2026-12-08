package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Attributes.Gender;
import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Character.Humanoid;
import Village.exceptions.MaintenanceException;
import Village.exceptions.VillageException;


public class Cottage extends Building {
    private static final int REST_FATIGUE_RECOVERY = 20;
    private final Gender allowedGender;

    public Cottage(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Gender allowedGender) {
        super(name, area, capacity, cleanliness, open);
        this.allowedGender = allowedGender;
    }

    public Gender getAllowedGender() {
        if (allowedGender != null) {
            return allowedGender;
        }
        for (Character c : occupants) {
            if (c != null && c.isAlive()) {
                return c.getGender();
            }
        }
        return null;
    }

    @Override
    public boolean canAdmit(Character c) {
        if (!(c instanceof Humanoid) || !c.isAlive()) {
            return false;
        }
        Gender requiredGender = getAllowedGender();
        return requiredGender == null || c.getGender() == requiredGender;
    }

    @Override
    public void performActivities() throws VillageException {
        if (!open || occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before further rest");
        }
        boolean anyRested = false;
        for (Character c : occupants) {
            if (!c.isAlive()) {
                continue;
            }
            if (c instanceof Humanoid humanoid) {
                if (humanoid instanceof Worker worker && worker.isWorking()) {
                    worker.stopWorking();
                } else {
                    humanoid.rest();
                }
                humanoid.decreaseFatigue(REST_FATIGUE_RECOVERY);
                anyRested = true;
            }
        }
        if (anyRested) {
            deteriorateCleanliness(1);
        }
    }
}
