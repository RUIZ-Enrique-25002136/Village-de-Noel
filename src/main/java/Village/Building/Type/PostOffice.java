package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Character;
import Village.Character.Types.PostalElf;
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
        performWorkSession(WORK_FATIGUE_COST);
    }
}
