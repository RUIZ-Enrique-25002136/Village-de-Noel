package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Capacities.Worker;
import Village.Character.Exceptions.CharacterRestingException;
import Village.Character.Humanoid;
import Village.exceptions.NotAliveException;

public class ChristmasFairy extends Humanoid implements Worker, FantasticBeing {

        public ChristmasFairy(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic) {
            super(name, gender, age, hunger, fatigue, christmasMagic);
        }
    @Override
    public void makeSound() {
            System.out.println("Shting");
        }
    public void stopWorking(){
            working = false;
            rest();
    }

    @Override
    public boolean isWorking() {
        return working;
    }

    @Override
    public void work() {
            if(!isResting()){
            working = true;
            System.out.println("exhause les souhaits des enfants...");
            setChristmasMagic(getChristmasMagic() + 10);}
            else System.out.println("Le personnage se repose, veuillez le faire arrêter de se reposer");
        }
        else throw new NotAliveException("Le personnage est mort");
    }
    @Override
    public void actFantastically() {
            System.out.println("s'envole");
            setChristmasMagic(getChristmasMagic() +10);
        }

    }
