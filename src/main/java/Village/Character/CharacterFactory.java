package Village.Character;

import Village.Character.Attributes.Gender;
import Village.Character.Types.*;
import Village.LycanthropeRessources.Attributes.AgeCategory;

import java.util.Locale;

/**
 * Fabrique statique (pattern Factory) permettant d'instancier les différents types
 * d'{@link Humanoid}s et de {@link Creature}s du Village de Noël.
 */
public final class CharacterFactory {

    private CharacterFactory() {
    }

    /**
     * Crée un humanoïde selon le type textuel fourni (insensible à la casse).
     * <p>Types supportés : {@code ELF}, {@code POSTALELF}, {@code FAIRY}, {@code CHILD}, {@code PRANKSTERELF}.</p>
     *
     * @param type              identifiant du type d'humanoïde
     * @param name              nom du personnage
     * @param gender            genre du personnage
     * @param age               âge du personnage
     * @param strength          force (paramètre homogène avec {@link #createCreature})
     * @param ageCategory       catégorie d'âge (paramètre homogène avec {@link #createCreature})
     * @param impetuosityFactor facteur d'impétuosité (paramètre homogène avec {@link #createCreature})
     * @return l'instance d'{@link Humanoid} créée
     * @throws IllegalArgumentException si le type est nul ou inconnu
     */
    public static Humanoid createHumanoid(String type, String name, Gender gender, int age, int strength, AgeCategory ageCategory, double impetuosityFactor) {
        if (type == null) {
            throw new IllegalArgumentException("Type de personnage inconnu.");
        }
        return switch (type.toUpperCase(Locale.ROOT)) {
            case "ELF" -> new ChristmasElf(name, gender, age, 0, 0, 0);
            case "POSTALELF" -> new PostalElf(name, gender, age, 0, 0, 0);
            case "FAIRY" -> new ChristmasFairy(name, gender, age, 0, 0, 0);
            case "CHILD" -> new ChildVisitor(name, gender, age, 0, 0, 0);
            case "PRANKSTERELF" -> new PranksterElfDecorator(new ChristmasElf(name, gender, age, 0, 0, 0));
            default -> throw new IllegalArgumentException("Type de personnage inconnu.");
        };
    }

    /**
     * Crée une créature selon le type textuel fourni (insensible à la casse).
     * <p>Types supportés : {@code SNOWMAN}, {@code WEREWOLF}, {@code NORTHERNSPIRIT}, {@code REINDEER}.</p>
     *
     * @param type              identifiant du type de créature
     * @param name              nom de la créature
     * @param gender            genre de la créature
     * @param age               âge de la créature
     * @param strength          force initiale (utilisée pour {@code WEREWOLF})
     * @param ageCategory       catégorie d'âge (utilisée pour {@code WEREWOLF})
     * @param impetuosityFactor facteur d'impétuosité (utilisé pour {@code WEREWOLF})
     * @return l'instance de {@link Creature} créée
     * @throws IllegalArgumentException si le type est nul ou inconnu
     */
    public static Creature createCreature(String type, String name, Gender gender, int age, int strength, AgeCategory ageCategory, double impetuosityFactor) {
        if (type == null) {
            throw new IllegalArgumentException("Type de personnage inconnu.");
        }
        return switch (type.toUpperCase(Locale.ROOT)) {
            case "SNOWMAN" -> new LivingSnowman(name, gender, age, 0, 0, 0);
            case "WEREWOLF" -> new Lycanthrope(name, gender, age, 0, 0, 0, ageCategory, strength, impetuosityFactor);
            case "NORTHERNSPIRIT" -> new NorthernSpirit(name, gender, age, 0, 0, 0);
            case "REINDEER" -> new Reindeer(name, gender, age, 0, 0, 0);
            default -> throw new IllegalArgumentException("Type de personnage inconnu.");
        };
    }
}
