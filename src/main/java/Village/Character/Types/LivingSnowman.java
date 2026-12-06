package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Creature;

public class LivingSnowman extends Creature {
    public LivingSnowman(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    int indoorDuration = 100;
    int meltingThreshold = 0;
    public void actFantastically(){
        System.out.println("lance une boule de neige");
        setChristmasMagic(getChristmasMagic() +10);
    }
    @Override
    public void makeSound(){
        System.out.println("scrich scrich scrich");
    }
}
