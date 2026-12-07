package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Creature;
import Village.Character.Exceptions.CharacterRestingException;
import Village.Character.Humanoid;

import java.util.List;

public class PranksterElfDecorator extends ChristmasElf {
    private final ChristmasElf wrappedElf;

    public PranksterElfDecorator(ChristmasElf wrappedElf) {
        super(wrappedElf.getName(), wrappedElf.getGender(), wrappedElf.getAge(),
                wrappedElf.getHunger(), wrappedElf.getFatigue(), wrappedElf.getChristmasMagic());
        this.wrappedElf = wrappedElf;
    }
    public void work() throws CharacterRestingException {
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


