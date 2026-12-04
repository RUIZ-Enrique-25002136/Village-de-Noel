package Village.Character;

import java.util.Random;

public class Lycanthrope extends Creature implements FantasticBeing{
    public Lycanthrope(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    public void makeSound(){
        System.out.println("AOUUUUUUUUUUUUUUUU");
    }

    @Override
    public void actFantastically() {
        System.out.println("Se transforme...");
        setChristmasMagic(getChristmasMagic()+10);
    }
    public boolean canInfiltrateHumanoids(){
        Random random = new Random();
        int p = random.nextInt(100) +1;
        return p > 50;
    }
}


