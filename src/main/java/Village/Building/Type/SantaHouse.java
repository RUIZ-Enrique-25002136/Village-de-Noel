package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Character;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

/**
 * Maison du Père Noël (Singleton thread-safe).
 * <p>
 * Sanctuaire privé toujours fermé : aucun personnage ne peut y entrer
 * et aucune maintenance n'y est requise.
 * </p>
 */
public class SantaHouse extends Building {
    private static volatile SantaHouse instance;

    private SantaHouse() {
        super("Santa's House", 200.0, 0, CleanlinessLevel.GOOD, false);
    }

    /**
     * Retourne l'instance unique de la Maison du Père Noël.
     *
     * @return l'instance singleton {@link SantaHouse}
     */
    public static SantaHouse getInstance() {
        if (instance == null) {
            synchronized (SantaHouse.class) {
                if (instance == null) {
                    instance = new SantaHouse();
                }
            }
        }
        return instance;
    }

    @Override
    public boolean canAdmit(Character c) {
        return false;
    }

    @Override
    public void setOpen(boolean open) {
        this.open = false;
    }

    @Override
    public boolean needsMaintenance() {
        return false;
    }

    @Override
    public void maintain() throws MaintenanceException {
        throw new MaintenanceException(name + " does not require maintenance");
    }

    @Override
    public void performActivities() throws VillageException {
        // No character can enter Santa's house.
    }
}
