package Village.Character.Types;

import Village.Building.Building;
import Village.Character.Attributes.Food;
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
    @Override
    public void rest() {
        wrappedElf.rest();
    }

    @Override
    public boolean isResting() {
        return wrappedElf.isResting();
    }

    @Override
    public void setRest(boolean resting) throws CharacterWorkingException {
        wrappedElf.setRest(resting);
    }

    @Override
    public void eatFood(Food food) {
        wrappedElf.eatFood(food);
    }

    @Override
    public void activate() {
        wrappedElf.activate();
    }

    @Override
    public void moveToBuiliding(Building b) throws CharacterRestingException {
        wrappedElf.moveToBuiliding(b);
    }

    @Override
    public int getHunger() {
        return wrappedElf.getHunger();
    }

    @Override
    public int getFatigue() {
        return wrappedElf.getFatigue();
    }

    @Override
    public Building getOccupes() {
        return wrappedElf.getOccupes();
    }

    @Override
    public void increaseMagic(int amount) {
        wrappedElf.increaseMagic(amount);
    }

    @Override
    public void decreaseMagic(int amount) {
        wrappedElf.decreaseMagic(amount);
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
    public void perceivePrank(PrankType prank) {
        wrappedElf.perceivePrank(prank);
    }

    @Override
    public void witnessFatalEncounter() {
        wrappedElf.witnessFatalEncounter();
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


