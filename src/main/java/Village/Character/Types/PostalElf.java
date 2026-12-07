package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Capacities.Worker;
import Village.Character.Exceptions.CharacterRestingException;
import Village.Character.Humanoid;
import Village.exceptions.NotAliveException;

public class PostalElf extends Humanoid implements Worker {

    public PostalElf(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    @Override
    public void makeSound() {
        System.out.println("OHHHHHHHHHHH, il me reste encore tant de livraison...");
    }
    @Override
    public void stopWorking(){
        working = false;
        rest();
    }

    @Override
    public boolean isWorking() {
        return working;
    }

    @Override
    public void work() throws CharacterRestingException {
        if(isAlive()){
            checkNotResting();
            this.working = true;
            System.out.println("FIOUUUUUUUUUUUUUUUUUU");
            setChristmasMagic(getChristmasMagic() +10);
        }
        else throw new NotAliveException("Le personnage est mort");
    }
}
