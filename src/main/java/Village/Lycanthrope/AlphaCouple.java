package Village.Lycanthrope;

import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class AlphaCouple {
    private static final Random RANDOM = new Random();
    private static int pupSequence = 1;

    private final Lycanthrope male;
    private final Lycanthrope female;

    public AlphaCouple(Lycanthrope male, Lycanthrope female) {
        this.male = male;
        this.female = female;
    }

    public Lycanthrope getMale() {
        return male;
    }

    public Lycanthrope getFemale() {
        return female;
    }

    public void displayCharacteristics() {
        System.out.println("Couple α :");
        System.out.println("  Mâle α : " + male);
        System.out.println("  Female α : " + female);
    }

    public List<Lycanthrope> reproduce(boolean packHasBeta) {
        int litterSize = 1 + RANDOM.nextInt(7);
        DominationRank pupRank = packHasBeta ? DominationRank.GAMMA : DominationRank.BETA;
        List<Lycanthrope> pups = new ArrayList<>(litterSize);
        for (int i = 1; i <= litterSize; i++) {
            Gender gender = RANDOM.nextBoolean() ? Gender.MALE : Gender.FEMALE;
            String pupName = "Young-" + (pupSequence++);
            int strength = 1 + RANDOM.nextInt(11);
            double impetuosity = 0.7 + (RANDOM.nextDouble() * 0.6);
            Lycanthrope pup = new Lycanthrope(pupName, gender, 0, 0, 0, 50,
                    AgeCategory.YOUNG, strength, impetuosity);
            pup.setRank(pupRank);
            pups.add(pup);
        }
        return pups;
    }

    @Override
    public String toString() {
        return String.format("Couple α [%s & %s]", male.getName(), female.getName());
    }
}
