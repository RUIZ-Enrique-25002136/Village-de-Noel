package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Capacities.Entertainable;
import Village.Character.Character;
import Village.Character.Creature;
import Village.Character.Humanoid;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

/**
 * Boutique de jouets servant de lieu de divertissement.
 * Fermée par défaut et interdite aux créatures.
 */
public class Shop extends Building {
    /**
     * Construit une boutique de jouets fermée par défaut.
     *
     * @param name        nom de la boutique
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     */
    public Shop(String name, double area, int capacity, CleanlinessLevel cleanliness) {
        super(name, area, capacity, cleanliness, false);
    }

    /**
     * Construit une boutique de jouets avec un état d'ouverture explicite.
     *
     * @param name        nom de la boutique
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     * @param open        ouverture initiale
     */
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
        if (!open || occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before further use");
        }
        boolean participated = false;
        for (Character c : occupants) {
            if (!c.isAlive() || (c instanceof Humanoid h && h.isWorking())) {
                continue;
            }
            c.activate();
            if (c instanceof Entertainable entertainable) {
                entertainable.haveFun();
            } else {
                c.increaseMagic(5);
            }
            participated = true;
        }
        if (participated) {
            deteriorateCleanliness(1);
        }
    }
}
