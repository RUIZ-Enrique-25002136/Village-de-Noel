package Village.Sorting.Criteria;

import Village.Character.Character;
import java.util.Comparator;

public enum CharacterSortCriteria {
    NAME(Comparator.comparing(Character::getName, String.CASE_INSENSITIVE_ORDER)),
    AGE(Comparator.comparingInt(Character::getAge)),
    HUNGER(Comparator.comparingInt(Character::getHunger)),
    FATIGUE(Comparator.comparingInt(Character::getFatigue)),
    CHRISTMAS_MAGIC(Comparator.comparingInt(Character::getChristmasMagic)),
    GENDER(Comparator.comparing(Character::getGender)),
    TYPE(Comparator.comparing((Character c) -> c.getClass().getSimpleName())),
    ALIVE(Comparator.comparing(Character::isAlive)),
    RESTING(Comparator.comparing(Character::isResting));

    private final Comparator<Character> comparator;

    CharacterSortCriteria(Comparator<Character> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Character> comparator(boolean ascending) {
        Comparator<Character> base = ascending ? comparator : comparator.reversed();
        return base.thenComparing(Character::getName, String.CASE_INSENSITIVE_ORDER);
    }
}