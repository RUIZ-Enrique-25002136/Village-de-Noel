package Village.Character.Types;

import Village.Building.Building;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Character;
import Village.Character.Creature;
import Village.Character.Humanoid;
import Village.exceptions.VillageException;

import java.util.List;
import java.util.Objects;

/**
 * Décorateur (pattern Decorator) ajoutant à un {@link ChristmasElf} la capacité
 * d'effectuer des farces tout en déléguant l'ensemble de son état et cycle de vie
 * à l'instance enveloppée.
 */
public class PranksterElfDecorator extends ChristmasElf {
    /** Lutin de Noël décoré vers lequel l'état et les comportements de base sont délégués. */
    private final ChristmasElf wrappedElf;

    /**
     * Construit un décorateur farceur autour d'un {@link ChristmasElf} existant.
     *
     * @param wrappedElf le lutin à décorer (non nul)
     */
    public PranksterElfDecorator(ChristmasElf wrappedElf) {
        super(Objects.requireNonNull(Objects.requireNonNull(wrappedElf, "wrappedElf cannot be null").getName()),
                wrappedElf.getGender(), wrappedElf.getAge(),
                wrappedElf.getHunger(), wrappedElf.getFatigue(), wrappedElf.getChristmasMagic());
        this.wrappedElf = wrappedElf;
    }

    @Override
    public String getName() {
        return wrappedElf.getName();
    }

    @Override
    public Gender getGender() {
        return wrappedElf.getGender();
    }

    @Override
    public int getAge() {
        return wrappedElf.getAge();
    }

    @Override
    public void setAge(int age) {
        wrappedElf.setAge(age);
    }

    @Override
    public void work() {
        wrappedElf.work();
    }

    @Override
    public void stopWorking() {
        wrappedElf.stopWorking();
    }

    @Override
    public boolean isWorking() {
        return wrappedElf.isWorking();
    }

    @Override
    public void actFantastically() {
        wrappedElf.actFantastically();
    }

    @Override
    public void makeSound() {
        wrappedElf.makeSound();
    }

    @Override
    public int getChristmasMagic() {
        return wrappedElf.getChristmasMagic();
    }

    @Override
    public void setChristmasMagic(int christmasMagic) {
        wrappedElf.setChristmasMagic(christmasMagic);
    }

    @Override
    public void rest() {
        wrappedElf.rest();
    }

    @Override
    public void activate() {
        wrappedElf.activate();
    }

    @Override
    public boolean isResting() {
        return wrappedElf.isResting();
    }

    @Override
    public void setRest() {
        wrappedElf.setRest();
    }

    @Override
    public int getFatigue() {
        return wrappedElf.getFatigue();
    }

    @Override
    public void increaseFatigue(int delta) {
        wrappedElf.increaseFatigue(delta);
    }

    @Override
    public void decreaseFatigue(int delta) {
        wrappedElf.decreaseFatigue(delta);
    }

    @Override
    public int getHunger() {
        return wrappedElf.getHunger();
    }

    @Override
    public void eatFood(Food food) {
        wrappedElf.eatFood(food);
    }

    @Override
    public boolean isAlive() {
        return wrappedElf.isAlive();
    }

    @Override
    public void setAlive(boolean alive) {
        wrappedElf.setAlive(alive);
    }

    @Override
    public Building getOccupes() {
        return wrappedElf.getOccupes();
    }

    @Override
    public void setOccupes(Building building) {
        wrappedElf.setOccupes(building);
    }

    @Override
    public void moveToBuiliding(Building building) throws VillageException {
        wrappedElf.moveToBuiliding(building);
    }

    @Override
    public void increaseMagic(int delta) {
        wrappedElf.increaseMagic(delta);
    }

    @Override
    public void decreaseMagic(int delta) {
        wrappedElf.decreaseMagic(delta);
    }

    @Override
    public void witnessFatalEncounter() {
        wrappedElf.witnessFatalEncounter();
    }

    @Override
    public void perceivePrank(PrankType prank) {
        wrappedElf.perceivePrank(prank);
    }

    /**
     * Réalise une farce qui augmente fortement la magie du décorateur
     * et affecte les humanoïdes au travail ainsi que les créatures vivantes.
     *
     * @param prank     la farce réalisée
     * @param humanoids liste des humanoïdes présents
     * @param creatures liste des créatures présentes
     */
    @Override
    public void performPrank(PrankType prank, List<Humanoid> humanoids, List<Creature> creatures) {
        if (prank != null && humanoids != null && creatures != null) {
            System.out.println(getName() + " fait une farce : " + prank);
            setChristmasMagic(getChristmasMagic() + 50);

            for (Humanoid h : humanoids) {
                if (h.isWorking() && h.isAlive()) {
                    h.perceivePrank(prank);
                }
            }

            for (Creature c : creatures) {
                if (c.isAlive()) c.perceivePrank(prank);
            }
        }
    }

    /** @return {@code true} si les attributs du lutin enveloppé correspondent à {@code other} */
    @Override
    public boolean compareTo(Character other) {
        return wrappedElf.compareTo(other);
    }

    /** Délègue l'écoulement d'un tour de simulation au lutin enveloppé. */
    @Override
    public void passTime() {
        wrappedElf.passTime();
    }

    /** Délègue la vérification de mort au lutin enveloppé. */
    @Override
    public void die() {
        wrappedElf.die();
    }

    /** Délègue l'augmentation de la faim au lutin enveloppé. */
    @Override
    public void increaseHunger(int delta) {
        wrappedElf.increaseHunger(delta);
    }

    /** Délègue la diminution de la faim au lutin enveloppé. */
    @Override
    public void decreaseHunger(int delta) {
        wrappedElf.decreaseHunger(delta);
    }

    /** @return {@code true} si le lutin enveloppé est affamé */
    @Override
    public boolean isStarving() {
        return wrappedElf.isStarving();
    }

    /** @return {@code true} si le lutin enveloppé est épuisé */
    @Override
    public boolean isExhausted() {
        return wrappedElf.isExhausted();
    }

    /** Délègue la modification du genre au lutin enveloppé. */
    @Override
    public void setGender(Gender gender) {
        wrappedElf.setGender(gender);
    }

    /** @return la représentation textuelle du lutin enveloppé */
    @Override
    public String toString() {
        return wrappedElf.toString();
    }

    /** Délègue l'affectation de la faim au lutin enveloppé. */
    @Override
    public void setHunger(int hunger) {
        wrappedElf.setHunger(hunger);
    }

    /**
     * Retourne le {@link ChristmasElf} sous-jacent décoré par cette instance.
     *
     * @return le {@link ChristmasElf} sous-jacent décoré par cette instance
     */
    public ChristmasElf unwrap() {
        return wrappedElf;
    }
}


