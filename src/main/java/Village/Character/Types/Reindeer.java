package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Creature;

public class Reindeer extends Creature {
    public Reindeer(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    @Override
    public void makeSound() {
        System.out.println("Brame");
    }
}