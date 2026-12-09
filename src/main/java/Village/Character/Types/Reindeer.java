package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Creature;

/**
 * Renne du Père Noël, créature pouvant être hébergée dans un enclos.
 */
public class Reindeer extends Creature {
    /**
     * Construit un renne.
     *
     * @param name           nom du renne
     * @param gender         genre
     * @param age            âge
     * @param hunger         faim initiale
     * @param fatigue        fatigue initiale
     * @param christmasMagic magie initiale
     */
    public Reindeer(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    @Override
    public void makeSound() {
        System.out.println("Brame");
    }
}