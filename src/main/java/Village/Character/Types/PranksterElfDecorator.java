package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Creature;
import Village.Character.Humanoid;

import java.util.List;
import java.util.Objects;

public class PranksterElfDecorator extends ChristmasElf {
    private final ChristmasElf wrappedElf;

    public PranksterElfDecorator(ChristmasElf wrappedElf) {
        super(Objects.requireNonNull(wrappedElf.getName()), wrappedElf.getGender(), wrappedElf.getAge(),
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
    public void performPrank(PrankType prank, List<Humanoid> humanoids, List<Creature> creatures) {
        if(prank != null){
        System.out.println(getName() + " fait une farce : " + prank);
        setChristmasMagic(getChristmasMagic() + 50);

        for (Humanoid h : humanoids) {
            if (!h.isWorking() && h.isAlive()) {
                h.perceivePrank(prank);            }
        }

        for (Creature c : creatures) {
            if(c.isAlive()) c.perceivePrank(prank);
        }
    }
    }

    public ChristmasElf unwrap() {
        return wrappedElf;
    }
}


