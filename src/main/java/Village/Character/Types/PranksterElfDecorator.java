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

public class PranksterElfDecorator extends ChristmasElf {
    private final ChristmasElf wrappedElf;

    public PranksterElfDecorator(ChristmasElf wrappedElf) {
        super(Objects.requireNonNull(wrappedElf.getName()), wrappedElf.getGender(), wrappedElf.getAge(),
                wrappedElf.getHunger(), wrappedElf.getFatigue(), wrappedElf.getChristmasMagic());
        this.wrappedElf = wrappedElf;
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

    @Override
    public boolean compareTo(Character other) {
        return wrappedElf.compareTo(other);
    }

    @Override
    public void passTime() {
        wrappedElf.passTime();
    }

    @Override
    public void die() {
        wrappedElf.die();
    }

    @Override
    public void increaseHunger(int delta) {
        wrappedElf.increaseHunger(delta);
    }

    @Override
    public void decreaseHunger(int delta) {
        wrappedElf.decreaseHunger(delta);
    }

    @Override
    public boolean isStarving() {
        return wrappedElf.isStarving();
    }

    @Override
    public boolean isExhausted() {
        return wrappedElf.isExhausted();
    }

    @Override
    public void setGender(Gender gender) {
        wrappedElf.setGender(gender);
    }

    @Override
    public String toString() {
        return wrappedElf.toString();
    }
    @Override
    public void setHunger(int hunger) {
        wrappedElf.setHunger(hunger);
    }
    public ChristmasElf unwrap() {
        return wrappedElf;
    }
}


