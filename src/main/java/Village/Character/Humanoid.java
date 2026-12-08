package Village.Character;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Exceptions.CharacterWorkingException;

public abstract class Humanoid extends Character{
    protected boolean working;
    public Humanoid(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
        boolean working = false;
    }
    public void witnessFatalEncounter(){
        setChristmasMagic(0);
    }
    public void perceivePrank(PrankType prank){
        if(!working){
            setChristmasMagic(getChristmasMagic() + prank.getMagicValue());
        }
    }

    public boolean isWorking() {
        return working;
    };

    public void setRest() {
        if (!isWorking())
        rest();
        else System.out.println("Le personnage travaille");

    }

}
