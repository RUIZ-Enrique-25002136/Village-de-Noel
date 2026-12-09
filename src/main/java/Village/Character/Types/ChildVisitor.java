package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Capacities.Entertainable;
import Village.Character.Humanoid;

/**
 * Enfant visiteur du Village de Noël.
 * <p>
 * Hérite de {@link Humanoid} et implémente {@link Entertainable} afin de profiter
 * des lieux de divertissement (boutique, terrain de jeu).
 * </p>
 */
public class ChildVisitor extends Humanoid implements Entertainable {
    /**
     * Construit un enfant visiteur.
     *
     * @param name           prénom de l'enfant
     * @param gender         genre
     * @param age            âge
     * @param hunger         faim initiale
     * @param fatigue        fatigue initiale
     * @param christmasMagic magie initiale
     */
    public ChildVisitor(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }

    /** Divertit l'enfant et augmente sa magie de Noël de 10 points. */
    public void haveFun(){
      setChristmasMagic(getChristmasMagic() +10);
    }

    @Override
    public void makeSound(){System.out.println("NANANANANERE");
    }
}
