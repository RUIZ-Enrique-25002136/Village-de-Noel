package Village.Character.Types;

import Village.Building.Building;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Creature;
import Village.Character.Exceptions.CharacterRestingException;
import Village.Character.Exceptions.CharacterWorkingException;
import Village.Character.Humanoid;

import java.util.List;

public class PranksterElfDecorator extends ChristmasElf {
    private final ChristmasElf wrappedElf;

    public PranksterElfDecorator(ChristmasElf wrappedElf) {
        super(wrappedElf.getName(), wrappedElf.getGender(), wrappedElf.getAge(),
                wrappedElf.getHunger(), wrappedElf.getFatigue(), wrappedElf.getChristmasMagic());
        this.wrappedElf = wrappedElf;
    }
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
    public void setRest() throws CharacterWorkingException {
        wrappedElf.setRest();
    }

    @Override
    public void checkNotResting() throws CharacterRestingException {
        wrappedElf.checkNotResting();
    }

    @Override
    public void checkNotWorking() throws CharacterWorkingException {
        wrappedElf.checkNotWorking();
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
    public void moveToBuiliding(Building building) throws CharacterRestingException {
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
        System.out.println(getName() + " fait une farce : " + prank);
        setChristmasMagic(getChristmasMagic() + 50);

        for (Humanoid h : humanoids) {
            if (!h.isWorking()) {
                h.setChristmasMagic(h.getChristmasMagic() + prank.getMagicValue());
            }
        }

        for (Creature c : creatures) {
            c.setChristmasMagic(c.getChristmasMagic() - prank.getMagicValue());
        }
    }

    public ChristmasElf unwrap() {
        return wrappedElf;
    }
}


