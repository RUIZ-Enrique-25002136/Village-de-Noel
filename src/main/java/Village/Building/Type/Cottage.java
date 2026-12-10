package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Attributes.Gender;
import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Character.Humanoid;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;


/**
 * Chalet de repos réservé aux {@link Humanoid}s.
 * <p>
 * Peut être restreint à un genre fixe, ou s'aligner dynamiquement sur le genre
 * du premier occupant vivant lorsqu'il est flexible ({@code allowedGender == null}).
 * </p>
 */
public class Cottage extends Building {
    private static final int REST_FATIGUE_RECOVERY = 20;
    private final Gender allowedGender;

    /**
     * Construit un chalet de repos.
     *
     * @param name          nom du chalet
     * @param area          superficie
     * @param capacity      capacité d'accueil
     * @param cleanliness   niveau de propreté initial
     * @param open          ouverture initiale
     * @param allowedGender genre autorisé (ou {@code null} pour un chalet mixte adaptatif)
     */
    public Cottage(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Gender allowedGender) {
        super(name, area, capacity, cleanliness, open);
        this.allowedGender = allowedGender;
    }

    /**
     * Détermine le genre actuellement autorisé dans le chalet.
     *
     * @return le genre fixé, celui du premier occupant vivant, ou {@code null} si libre
     */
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
