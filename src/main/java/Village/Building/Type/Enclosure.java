package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Character;
import Village.Character.Creature;
import Village.exceptions.VillageException;

public class Enclosure<T extends Creature> extends Building {
    private static final int REST_FATIGUE_RECOVERY = 20;
    private final Class<T> creatureType;

    public Enclosure(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Class<T> creatureType) {
        super(name, area, capacity, cleanliness, open);
        this.creatureType = creatureType;
    }

    public Class<T> getCreatureType() {
        return creatureType;
    }

    @Override
    public boolean canAdmit(Character c) {
        if (!(c instanceof Creature) || !c.isAlive()) {
            return false;
        }
        if (creatureType != null && !creatureType.isInstance(c)) {
            return false;
        }
        if (!occupants.isEmpty() && !occupants.get(0).getClass().equals(c.getClass())) {
            return false;
        }
        return true;
    }

    @Override
    public void performActivities() throws VillageException {
        if (occupants.isEmpty()) {
            return;
        }
        for (Character c : occupants) {
            c.rest();
            c.decreaseFatigue(REST_FATIGUE_RECOVERY);
        }
        deteriorateCleanliness(1);
    }
}
