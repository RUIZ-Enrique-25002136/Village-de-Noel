package Village.Character.Types;
import Village.Building.Building;
import Village.Character.Attributes.Gender;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Creature;

public class LivingSnowman extends Creature implements FantasticBeing {
    public LivingSnowman(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    int indoorDuration = 100;
    int meltingThreshold = 0;
    @Override
    public void actFantastically(){
        System.out.println("lance une boule de neige");
        setChristmasMagic(getChristmasMagic() +10);}
    @Override
    public void makeSound(){
        System.out.println("scrich scrich scrich");
    }
    public void melt(){
        if(this.getOccupes() != null){
        System.out.println("Le bonhomme de neige fond...");
        indoorDuration -= 10;
        meltingThreshold +=10;
        if (meltingThreshold >= 100){ this.setAlive(false);this.meltingThreshold = 100;}
        }
        else {indoorDuration = 100 ; meltingThreshold  = 0;}}
}
