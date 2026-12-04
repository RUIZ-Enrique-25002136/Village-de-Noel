package Village.Character;

import java.sql.SQLOutput;

public class Reindeer extends Creature{
    public Reindeer(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    public void makeSound() {
        System.out.println("Brame");
    }
}