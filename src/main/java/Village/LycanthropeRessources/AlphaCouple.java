package Village.LycanthropeRessources;

import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.LycanthropeRessources.Attributes.DominationRank;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


/**
 * Représente le couple alpha (mâle et femelle dominants) d'une meute ({@link Pack}).
 * <p>
 * Le couple alpha est seul habilité à se reproduire lors de la saison des amours.
 * </p>
 */
public class AlphaCouple {
    private static final Random RANDOM = new Random();
    private static int pupSequence = 1;

    private final Lycanthrope male;
    private final Lycanthrope female;

    /**
     * Construit un couple alpha à partir d'un mâle et d'une femelle.
     *
     * @param male   le mâle alpha
     * @param female la femelle alpha
     */
    public AlphaCouple(Lycanthrope male, Lycanthrope female) {
        this.male = male;
        this.female = female;
    }

    /**
     * Retourne le mâle alpha du couple.
     *
     * @return le mâle alpha du couple
     */
    public Lycanthrope getMale() {
        return male;
    }

    /**
     * Retourne la femelle alpha du couple.
     *
     * @return la femelle alpha du couple
     */
    public Lycanthrope getFemale() {
        return female;
    }

    /** Affiche la composition du couple alpha sur la sortie standard. */
    public void displayCharacteristics() {
        System.out.println("Couple α :");
        System.out.println("  Mâle α : " + male);
        System.out.println("  Female α : " + female);
    }

    /**
     * Génère une portée aléatoire de 1 à 7 jeunes lycanthropes de rang {@link DominationRank#DELTA}.
     *
     * @return la liste des louveteaux nés de cette portée
     */
    public List<Lycanthrope> reproduce() {
        int litterSize = 1 + RANDOM.nextInt(7);
        List<Lycanthrope> pups = new ArrayList<>(litterSize);
        for (int i = 1; i <= litterSize; i++) {
            Gender gender = RANDOM.nextBoolean() ? Gender.MALE : Gender.FEMALE;
            String pupName = "Young-" + (pupSequence++);
            int strength = 1 + RANDOM.nextInt(11);
            double impetuosity = 0.7 + (RANDOM.nextDouble() * 0.6);
            Lycanthrope pup = new Lycanthrope(pupName, gender, 0, 0, 0, 50,
                    AgeCategory.YOUNG, strength, impetuosity);
            pup.setRank(DominationRank.DELTA);
            pups.add(pup);
        }
        return pups;
    }

    @Override
    public String toString() {
        return String.format("Couple α [%s & %s]", male.getName(), female.getName());
    }
}
