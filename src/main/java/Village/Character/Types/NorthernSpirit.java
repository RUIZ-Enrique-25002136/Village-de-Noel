package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Creature;

public class NorthernSpirit extends Creature implements FantasticBeing {
    public NorthernSpirit(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    @Override
    public void makeSound(){
        System.out.println("Glaglagla");
    }
    @Override
    public void actFantastically() {
        System.out.println("Brise de glace");
        setChristmasMagic(getChristmasMagic() +10);
    }
}
