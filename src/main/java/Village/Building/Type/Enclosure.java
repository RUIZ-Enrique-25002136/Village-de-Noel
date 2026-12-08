package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Character;
import Village.Character.Creature;
import Village.exceptions.MaintenanceException;
import Village.exceptions.VillageException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    public List<T> getCreatures() {
        List<T> creatures = new ArrayList<>();
        for (Character c : occupants) {
            if (c != null) {
                @SuppressWarnings("unchecked")
                T creature = (T) c;
                creatures.add(creature);
            }
        }
        return Collections.unmodifiableList(creatures);
    }

    @Override
    public boolean canAdmit(Character c) {
        if (!(c instanceof Creature) || !c.isAlive()) {
            return false;
        }
        if (creatureType != null && !creatureType.isInstance(c)) {
            return false;
        }
        for (Character occupant : occupants) {
            if (occupant != null && occupant.isAlive()) {
                return occupant.getClass().equals(c.getClass());
            }
        }
        return true;
    }

    @Override
    public void performActivities() throws VillageException {
        if (!open || occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before further use");
        }
        boolean anyRested = false;
        for (Character c : occupants) {
            if (!c.isAlive()) {
                continue;
            }
            c.rest();
            c.decreaseFatigue(REST_FATIGUE_RECOVERY);
            anyRested = true;
        }
        if (anyRested) {
            deteriorateCleanliness(1);
        }
    }
}
