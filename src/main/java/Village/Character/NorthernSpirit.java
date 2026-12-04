package Village.Character;

public class NorthernSpirit extends Creature implements FantasticBeing{
    public NorthernSpirit(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }

    public void makeSound(){
        System.out.println("Glaglagla");
    }

    public void actFantastically() {
        System.out.println("Brise de glace");
        setChristmasMagic(getChristmasMagic() +10);
    }
}
