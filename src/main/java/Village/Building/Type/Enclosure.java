package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Character;
import Village.Character.Creature;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Enclos générique destiné au repos d'une espèce de {@link Creature}.
 * <p>
 * Garantit l'homogénéité d'espèce : tous les occupants doivent correspondre
 * au type paramétré (si fourni) et à la classe concrète du premier occupant vivant.
 * </p>
 *
 * @param <T> le type de créature hébergé par cet enclos
 */
public class Enclosure<T extends Creature> extends Building {
    private static final int REST_FATIGUE_RECOVERY = 20;
    private final Class<T> creatureType;

    /**
     * Construit un enclos pour un type donné de créatures.
     *
     * @param name         nom de l'enclos
     * @param area         superficie
     * @param capacity     capacité d'accueil
     * @param cleanliness  niveau de propreté initial
     * @param open         ouverture initiale
     * @param creatureType classe attendue des créatures (peut être {@code null} pour auto-détection)
     */
    public Enclosure(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Class<T> creatureType) {
        super(name, area, capacity, cleanliness, open);
        this.creatureType = creatureType;
    }

    /**
     * Retourne la classe de créature configurée pour cet enclos.
     *
     * @return la classe de créature configurée pour cet enclos
     */
    public Class<T> getCreatureType() {
        return creatureType;
    }

    /**
     * Retourne la liste typée des créatures actuellement dans l'enclos.
     *
     * @return une vue non modifiable des créatures occupantes
     */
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
