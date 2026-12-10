package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Capacities.Entertainable;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Character;
import Village.Character.Humanoid;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

/**
 * Terrain de jeu public permettant aux personnages divertissables, fantastiques
 * ou humanoïdes de se divertir.
 * <p>
 * Se salit plus rapidement que les autres bâtiments selon {@code dirtRate}.
 * </p>
 */
public class Playground extends Building {
    /** Taux de dégradation de la propreté par défaut. */
    public static final int DEFAULT_DIRT_RATE = 2;
    private final int dirtRate;

    /**
     * Construit un terrain de jeu avec un taux de salissure personnalisé.
     *
     * @param name        nom du terrain
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     * @param open        ouverture initiale
     * @param dirtRate    nombre d'étapes de dégradation par session (>= 1)
     * @throws IllegalArgumentException si {@code dirtRate < 1}
     */
    public Playground(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, int dirtRate) {
        super(name, area, capacity, cleanliness, open);
        if (dirtRate < 1) {
            throw new IllegalArgumentException("Dirt rate must be at least 1");
        }
        this.dirtRate = dirtRate;
    }

    /**
     * Construit un terrain de jeu avec le taux de salissure par défaut ({@value #DEFAULT_DIRT_RATE}).
     *
     * @param name        nom du terrain
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     * @param open        ouverture initiale
     */
    public Playground(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        this(name, area, capacity, cleanliness, open, DEFAULT_DIRT_RATE);
    }

    /** @return le nombre d'étapes de dégradation appliquées à chaque activité */
    public int getDirtRate() {
        return dirtRate;
    }

    @Override
    public boolean canAdmit(Character c) {
        if (c == null || !c.isAlive()) {
            return false;
        }
        return c instanceof Entertainable || c instanceof FantasticBeing || c instanceof Humanoid;
    }

    @Override
    public void performActivities() throws VillageException {
        if (!open || occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires frequent maintenance before further use");
        }
        boolean participated = false;
        for (Character c : occupants) {
            if (!c.isAlive() || (c instanceof Humanoid h && h.isWorking())) {
                continue;
            }
            c.activate();
            if (c instanceof Entertainable entertainable) {
                entertainable.haveFun();
            } else if (c instanceof FantasticBeing fantasticBeing) {
                fantasticBeing.actFantastically();
            } else {
                c.increaseMagic(5);
            }
            participated = true;
        }
        if (participated) {
            deteriorateCleanliness(dirtRate);
        }
    }
}
