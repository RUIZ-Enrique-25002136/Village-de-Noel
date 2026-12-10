package Village.Sorting.Criteria;

import Village.Character.Character;

import java.util.Comparator;

/**
 * Critères de tri disponibles pour ordonner les {@link Character}s du village.
 */
public enum CharacterSortCriteria {
    /** Tri alphabétique sur le nom du personnage (insensible à la casse). */
    NAME(Comparator.comparing(Character::getName, String.CASE_INSENSITIVE_ORDER)),
    /** Tri selon l'âge du personnage. */
    AGE(Comparator.comparingInt(Character::getAge)),
    /** Tri selon le niveau de faim. */
    HUNGER(Comparator.comparingInt(Character::getHunger)),
    /** Tri selon le niveau de fatigue. */
    FATIGUE(Comparator.comparingInt(Character::getFatigue)),
    /** Tri selon le niveau de magie de Noël. */
    CHRISTMAS_MAGIC(Comparator.comparingInt(Character::getChristmasMagic)),
    /** Tri selon le genre du personnage. */
    GENDER(Comparator.comparing(Character::getGender)),
    /** Tri selon le nom simple de la classe concrète du personnage. */
    TYPE(Comparator.comparing((Character c) -> c.getClass().getSimpleName())),
    /** Tri selon l'état vital du personnage. */
    ALIVE(Comparator.comparing(Character::isAlive)),
    /** Tri selon l'état de repos du personnage. */
    RESTING(Comparator.comparing(Character::isResting));

    private final Comparator<Character> comparator;

    CharacterSortCriteria(Comparator<Character> comparator) {
        this.comparator = comparator;
    }

    /**
     * Retourne un comparateur configuré selon ce critère et le sens de tri demandé,
     * avec un départage secondaire par nom (insensible à la casse).
     *
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     * @return le comparateur prêt à l'emploi
     */
    public Comparator<Character> comparator(boolean ascending) {
        Comparator<Character> base = ascending ? comparator : comparator.reversed();
        return base.thenComparing(Character::getName, String.CASE_INSENSITIVE_ORDER);
    }
}
