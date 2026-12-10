package Village.Character;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;

import java.util.Random;

/**
 * Classe abstraite représentant une créature du Village de Noël
 * (renne, bonhomme de neige, esprit du Nord ou lycanthrope).
 * <p>
 * Les créatures perdent de la magie lorsqu'elles subissent une farce et peuvent
 * tenter de dévorer un {@link Humanoid}.
 * </p>
 */
public abstract class Creature extends Character {
    private static final Random RANDOM = new Random();

    /**
     * Construit une créature avec ses attributs vitaux initiaux.
     *
     * @param name           nom de la créature
     * @param gender         genre de la créature
     * @param age            âge
     * @param hunger         faim initiale dans [0, 100]
     * @param fatigue        fatigue initiale dans [0, 100]
     * @param christmasMagic magie initiale dans [0, 100]
     */
    public Creature(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic) {
        super(name, gender, age, hunger, fatigue, christmasMagic);
    }

    /**
     * Fait réagir la créature à une farce, ce qui réduit sa magie de Noël.
     *
     * @param prank la farce subie (ignorée si {@code null})
     */
    public void perceivePrank(PrankType prank) {
        if (prank == null) {
            return;
        }
        decreaseMagic(prank.getMagicValue());
    }

    /**
     * Tente de dévorer un humanoïde vivant lorsque la créature ne se repose pas.
     * <p>
     * Probabilité de réussite : 90 % si la cible se repose ({@code p > 10}),
     * 10 % sinon ({@code p > 90}).
     * </p>
     *
     * @param target l'humanoïde ciblé
     * @return {@code true} si la cible a été tuée lors de l'attaque, {@code false} sinon
     */
    public boolean devour(Humanoid target) {
        if (target != null && target.isAlive() && !this.isResting()) {
            int p = RANDOM.nextInt(100) + 1;
            if (target.isResting()) {
                if (p > 10) {
                    target.setAlive(false);
                }
            } else {
                if (p > 90) {
                    target.setAlive(false);
                }
            }
            return !target.isAlive();
        }
        System.out.println("La créature ne peut attaquer.");
        return false;
    }
}
