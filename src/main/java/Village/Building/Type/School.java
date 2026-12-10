package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Character;
import Village.Character.Humanoid;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

/**
 * École de magie du village réservée aux êtres fantastiques ({@link FantasticBeing}).
 */
public class School extends Building {
    /**
     * Construit une école de magie.
     *
     * @param name        nom de l'école
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     * @param open        ouverture initiale
     */
    public School(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        super(name, area, capacity, cleanliness, open);
    }

    @Override
    public boolean canAdmit(Character c) {
        return c != null && c.isAlive() && c instanceof FantasticBeing;
    }

    @Override
    public void performActivities() throws VillageException {
        if (!open || occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before further lessons");
        }
        boolean anyParticipated = false;
        for (Character c : occupants) {
            if (!c.isAlive() || (c instanceof Humanoid h && h.isWorking())) {
                continue;
            }
            c.activate();
            if (c instanceof FantasticBeing fantasticBeing) {
                fantasticBeing.actFantastically();
            }
            anyParticipated = true;
        }
        if (anyParticipated) {
            deteriorateCleanliness(1);
        }
    }
}
