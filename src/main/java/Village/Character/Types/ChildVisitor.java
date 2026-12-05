package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Capacities.Entertainable;
import Village.Character.Character;

public class ChildVisitor extends Character implements Entertainable {
    public ChildVisitor(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    public void haveFun(){
        setChristmasMagic(getChristmasMagic() +10);
    }
    public void makeSound(){
        System.out.println("NANANANANERE");
    }
}
