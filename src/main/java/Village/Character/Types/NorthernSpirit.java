package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Creature;

/**
 * Esprit du Nord, créature fantastique maîtrisant les éléments hivernaux.
 */
public class NorthernSpirit extends Creature implements FantasticBeing {
    /**
     * Construit un esprit du Nord.
     *
     * @param name           nom de l'esprit
     * @param gender         genre
     * @param age            âge
     * @param hunger         faim initiale
     * @param fatigue        fatigue initiale
     * @param christmasMagic magie initiale
     */
    public NorthernSpirit(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    @Override
    public void makeSound(){
        System.out.println("Glaglagla");
    }

    /** Déclenche une brise de glace et augmente la magie de Noël de 10 points. */
    @Override
    public void actFantastically() {
        System.out.println("Brise de glace");
        setChristmasMagic(getChristmasMagic() +10);
    }
}
