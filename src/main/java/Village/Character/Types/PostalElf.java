package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Capacities.Worker;
import Village.Character.Humanoid;

/**
 * Lutin postal chargé de la distribution du courrier et des livraisons au bureau de poste.
 */
public class PostalElf extends Humanoid implements Worker {

    /**
     * Construit un lutin postal.
     *
     * @param name           nom du lutin postal
     * @param gender         genre
     * @param age            âge
     * @param hunger         faim initiale
     * @param fatigue        fatigue initiale
     * @param christmasMagic magie initiale
     */
    public PostalElf(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    @Override
    public void makeSound() {
        System.out.println("OHHHHHHHHHHH, il me reste encore tant de livraison...");
    }

    /** Interrompt le travail et place le lutin postal au repos. */
    @Override
    public void stopWorking(){
        working = false;
        rest();
    }

    @Override
    public boolean isWorking() {
        return working;
    }

    /** Fait travailler le lutin postal s'il n'est pas au repos (+10 magie). */
    @Override
    public void work() {
        if(!isResting()){
        working = true;
        System.out.println("Fiouuuuuuuuuuuuuuu");
        setChristmasMagic(getChristmasMagic() +10);}
    else System.out.println("Le personnage se repose, veuillez le faire arrêter de se reposer");
    }
}
