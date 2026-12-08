package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Capacities.Worker;
import Village.Character.Creature;
import Village.Character.Exceptions.CharacterRestingException;
import Village.Character.Humanoid;
import Village.exceptions.NotAliveException;

import java.util.List;

public class ChristmasElf extends Humanoid implements Worker, FantasticBeing {
    public ChristmasElf(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic) {
        super(name, gender, age, hunger, fatigue, christmasMagic);
    }

    @Override
    public void actFantastically() {
        System.out.println("bouge ses grandes oreilles");
        setChristmasMagic(getChristmasMagic() +10);
    }

    @Override
    public void makeSound() {
        System.out.println("brouah");
    }

    @Override
    public void work() throws CharacterRestingException {
        if(isAlive()){
            checkNotResting();
        this.working = true;
        System.out.println("distribue les cadeaux...");
        setChristmasMagic(getChristmasMagic() +10);
        }
        else throw new NotAliveException("Le personnage est mort");
    }

    @Override
    public void stopWorking() {
        this.working = false;
        rest();
    }

    @Override
    public boolean isWorking() {
        return working;
    }
    public void performPrank(PrankType prank, List<Humanoid> humanoids, List<Creature> creatures){
    }
}
