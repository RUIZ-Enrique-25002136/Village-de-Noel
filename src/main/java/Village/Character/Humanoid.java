package Village.Character;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;

/**
 * Classe abstraite représentant les personnages humanoïdes du Village de Noël
 * (lutins, fées, enfants visiteurs).
 * <p>
 * Un humanoïde peut travailler, percevoir positivement des farces lorsqu'il est inactif,
 * et perdre toute sa magie s'il est témoin d'une rencontre fatale.
 * </p>
 */
public abstract class Humanoid extends Character {
    /** Indique si l'humanoïde est actuellement en train de travailler. */
    protected boolean working;

    /**
     * Construit un humanoïde (initialement au repos professionnel, {@code working = false}).
     *
     * @param name           nom du personnage
     * @param gender         genre du personnage
     * @param age            âge
     * @param hunger         faim initiale
     * @param fatigue        fatigue initiale
     * @param christmasMagic magie de Noël initiale
     */
    public Humanoid(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic) {
        super(name, gender, age, hunger, fatigue, christmasMagic);
        this.working = false;
    }

    /** Réduit immédiatement la magie de Noël à 0 lorsqu'une rencontre fatale est observée. */
    public void witnessFatalEncounter() {
        setChristmasMagic(0);
    }

    /**
     * Fait percevoir une farce à l'humanoïde : s'il ne travaille pas,
     * sa magie de Noël augmente de la valeur de la farce.
     *
     * @param prank la farce perçue (ignorée si {@code null})
     */
    public void perceivePrank(PrankType prank) {
        if (!working && prank != null) {
            increaseMagic(prank.getMagicValue());
        }
    }

    /**
     * Indique si l'humanoïde est actuellement en train de travailler.
     *
     * @return {@code true} si l'humanoïde est en train de travailler
     */
    public boolean isWorking() {
        return working;
    }

    /**
     * Met l'humanoïde au repos s'il n'est pas en train de travailler.
     */
    public void setRest() {
        if (!isWorking()) {
            rest();
        } else {
            System.out.println("Le personnage travaille");
        }
    }
}
