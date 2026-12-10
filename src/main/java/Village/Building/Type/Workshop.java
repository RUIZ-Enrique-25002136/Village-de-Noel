package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Character;
import Village.Character.Types.ChristmasElf;
import Village.Character.Types.ChristmasFairy;
import Village.Exceptions.VillageException;

/**
 * Atelier de fabrication de jouets accueillant les {@link ChristmasElf} et {@link ChristmasFairy}.
 */
public class Workshop extends Building {
    private static final int WORK_FATIGUE_COST = 10;

    /**
     * Construit un atelier de jouets.
     *
     * @param name        nom de l'atelier
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     * @param open        ouverture initiale
     */
    public Workshop(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        super(name, area, capacity, cleanliness, open);
    }

    @Override
    public boolean canAdmit(Character c) {
        return (c instanceof ChristmasElf || c instanceof ChristmasFairy) && c.isAlive();
    }

    @Override
    public void performActivities() throws VillageException {
        performWorkSession(WORK_FATIGUE_COST);
    }
}
