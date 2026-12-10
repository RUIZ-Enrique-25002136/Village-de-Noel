package Village.Sorting.Criteria;

import Village.Building.Building;
import java.util.Comparator;

public enum BuildingSortCriteria {
    NAME(Comparator.comparing(Building::getName, String.CASE_INSENSITIVE_ORDER)),
    TYPE(Comparator.comparing((Building b) -> b.getClass().getSimpleName())),
    AREA(Comparator.comparingDouble(Building::getArea)),
    CAPACITY(Comparator.comparingInt(Building::getCapacity)),
    OCCUPANTS(Comparator.comparingInt(Building::getOccupantsCount)),
    CLEANLINESS(Comparator.comparing(Building::getCleanliness)),
    OPEN(Comparator.comparing(Building::isOpen));

    private final Comparator<Building> comparator;

    BuildingSortCriteria(Comparator<Building> comparator) {
        this.comparator = comparator;
    }
    public Comparator<Building> comparator(boolean ascending) {
        Comparator<Building> base = ascending ? comparator : comparator.reversed();
        return base.thenComparing(Building::getName, String.CASE_INSENSITIVE_ORDER);
    }
}