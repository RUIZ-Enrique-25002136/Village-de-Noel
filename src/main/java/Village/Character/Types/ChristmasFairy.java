package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Capacities.Worker;
import Village.Character.Humanoid;

/**
 * Fée de Noël exauçant les souhaits des enfants et dotée de pouvoirs fantastiques.
 */
public class ChristmasFairy extends Humanoid implements Worker, FantasticBeing {

        /**
         * Construit une fée de Noël.
         *
         * @param name           nom de la fée
         * @param gender         genre
         * @param age            âge
         * @param hunger         faim initiale
         * @param fatigue        fatigue initiale
         * @param christmasMagic magie initiale
         */
        public ChristmasFairy(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic) {
            super(name, gender, age, hunger, fatigue, christmasMagic);
        }
    @Override
    public void makeSound() {
            System.out.println("Shting");
        }

    /** Interrompt le travail et place la fée au repos. */
    @Override
    public void stopWorking() {
        working = false;
        rest();
    }

    @Override
    public boolean isWorking() {
        return working;
    }

    /** Fait travailler la fée si elle ne se repose pas (+10 magie). */
    @Override
    public void work() {
            if(!isResting()){
            working = true;
            System.out.println("exhause les souhaits des enfants...");
            setChristmasMagic(getChristmasMagic() + 10);}
            else System.out.println("Le personnage se repose, veuillez le faire arrêter de se reposer");
        }

    /** Fait voler la fée et augmente sa magie de Noël de 10 points. */
    @Override
    public void actFantastically() {

            System.out.println("s'envole");
            setChristmasMagic(getChristmasMagic() +10);}


    }
