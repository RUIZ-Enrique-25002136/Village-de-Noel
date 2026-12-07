package Village.Character;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;

import java.util.Random;

public abstract class Creature extends Character {
    public Creature(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic) {
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    public void perceivePrank(PrankType prank){
        setChristmasMagic(getChristmasMagic() - prank.getMagicValue());
    }
    public boolean devour(Humanoid target) {
        if(target == null) throw new NullPointerException("Le personnage n'existe pas");
        if (target.isAlive()) {
            Random random = new Random();
            int p = random.nextInt(100) + 1;
            if (target.isResting()) {
                if (p > 10) {
                    target.setAlive(false);
                }
                ;
            } else {
                if (p > 90) {
                    target.setAlive(false);
                }
            }
        }
    return !isAlive();
    }

    }