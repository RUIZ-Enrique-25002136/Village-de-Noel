package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Capacities.Worker;
import Village.Character.Creature;
import Village.Character.Humanoid;

import java.util.List;

/**
 * Lutin de Noël travaillant à la fabrication des jouets.
 * <p>
 * Peut également être décoré par {@link PranksterElfDecorator} pour devenir farceur.
 * </p>
 */
public class ChristmasElf extends Humanoid implements Worker, FantasticBeing {
    /**
     * Construit un lutin de Noël.
     *
     * @param name           nom du lutin
     * @param gender         genre
     * @param age            âge
     * @param hunger         faim initiale
     * @param fatigue        fatigue initiale
     * @param christmasMagic magie initiale
     */
    public ChristmasElf(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic) {
        super(name, gender, age, hunger, fatigue, christmasMagic);
    }

    /** Manifeste une capacité fantastique et augmente la magie de Noël de 10 points. */
    @Override
    public void actFantastically() {
        System.out.println("bouge ses grandes oreilles");
        setChristmasMagic(getChristmasMagic() +10);
    }

    @Override
    public void makeSound() {
        System.out.println("brouah");}

    /** Fait travailler le lutin s'il n'est pas au repos (+10 magie). */
    @Override
    public void work() {
        if(!isResting()){
        this.working = true;
        System.out.println("distribue les cadeaux...");
        setChristmasMagic(getChristmasMagic() +10);}
        else System.out.println("Le personnage se repose, veuillez le faire arrêter de se reposer");

    }

    /** Arrête le travail et place le lutin au repos. */
    @Override
    public void stopWorking() {
        this.working = false;
        rest();
    }

    @Override
    public boolean isWorking() {
        return working;
    }

    /**
     * Point d'extension pour l'exécution d'une farce (sans effet sur un lutin standard ;
     * implémenté par {@link PranksterElfDecorator}).
     *
     * @param prank     la farce à exécuter
     * @param humanoids les humanoïdes cibles
     * @param creatures les créatures cibles
     */
    public void performPrank(PrankType prank, List<Humanoid> humanoids, List<Creature> creatures){
    }
}
