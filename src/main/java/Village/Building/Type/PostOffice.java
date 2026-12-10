package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Character.Types.PostalElf;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

/**
 * Bureau de poste du village où travaillent exclusivement les {@link PostalElf}.
 */
public class PostOffice extends Building {
    private static final int WORK_FATIGUE_COST = 10;

    /**
     * Construit un bureau de poste.
     *
     * @param name        nom du bureau de poste
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     * @param open        ouverture initiale
     */
    public PostOffice(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        super(name, area, capacity, cleanliness, open);
    }

    @Override
    public boolean canAdmit(Character c) {
        return c instanceof PostalElf && c.isAlive();
    }

    @Override
    public void performActivities() throws VillageException {
        if (!open || occupants.isEmpty()) {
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
                if (c instanceof Worker worker) {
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
