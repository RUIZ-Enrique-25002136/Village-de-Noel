package Village.Sorting.Criteria;

import Village.Building.Building;

import java.util.Comparator;

/**
 * Critères de tri disponibles pour ordonner les {@link Building}s du village.
 */
public enum BuildingSortCriteria {
    /** Tri alphabétique sur le nom du bâtiment (insensible à la casse). */
    NAME(Comparator.comparing(Building::getName, String.CASE_INSENSITIVE_ORDER)),
    /** Tri selon le nom simple de la classe concrète du bâtiment. */
    TYPE(Comparator.comparing((Building b) -> b.getClass().getSimpleName())),
    /** Tri selon la superficie du bâtiment en mètres carrés. */
    AREA(Comparator.comparingDouble(Building::getArea)),
    /** Tri selon la capacité maximale d'accueil. */
    CAPACITY(Comparator.comparingInt(Building::getCapacity)),
    /** Tri selon le nombre d'occupants actuellement présents. */
    OCCUPANTS(Comparator.comparingInt(Building::getOccupantsCount)),
    /** Tri selon le niveau de propreté. */
    CLEANLINESS(Comparator.comparing(Building::getCleanliness)),
    /** Tri selon l'état d'ouverture du bâtiment. */
    OPEN(Comparator.comparing(Building::isOpen));

    private final Comparator<Building> comparator;

    BuildingSortCriteria(Comparator<Building> comparator) {
        this.comparator = comparator;
    }

    /**
     * Retourne un comparateur configuré selon ce critère et le sens de tri demandé,
     * avec un départage secondaire par nom (insensible à la casse).
     *
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     * @return le comparateur prêt à l'emploi
     */
    public Comparator<Building> comparator(boolean ascending) {
        Comparator<Building> base = ascending ? comparator : comparator.reversed();
        return base.thenComparing(Building::getName, String.CASE_INSENSITIVE_ORDER);
    }
}
