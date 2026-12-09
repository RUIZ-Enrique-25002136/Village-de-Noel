package Village.Character.Types;
import Village.Building.Building;
import Village.Character.Attributes.Gender;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Creature;

/**
 * Bonhomme de neige vivant.
 * <p>
 * Lorsqu'il séjourne à l'intérieur d'un bâtiment, il fond progressivement jusqu'à
 * atteindre un seuil critique (100) qui entraîne sa disparition. À l'extérieur,
 * il retrouve son état normal.
 * </p>
 */
public class LivingSnowman extends Creature implements FantasticBeing {
    /**
     * Construit un bonhomme de neige vivant.
     *
     * @param name           nom du bonhomme de neige
     * @param gender         genre
     * @param age            âge
     * @param hunger         faim initiale
     * @param fatigue        fatigue initiale
     * @param christmasMagic magie initiale
     */
    public LivingSnowman(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    /** Durée restante avant fonte complète à l'intérieur (100 à 0). */
    int indoorDuration = 100;
    /** Pourcentage cumulé de fonte à l'intérieur (0 à 100). */
    int meltingThreshold = 0;

    /** Lance une boule de neige et augmente la magie de Noël de 10 points. */
    @Override
    public void actFantastically(){
        System.out.println("lance une boule de neige");
        setChristmasMagic(getChristmasMagic() +10);}
    @Override
    public void makeSound(){
        System.out.println("scrich scrich scrich");
    }

    /**
     * Fait fondre le bonhomme de neige s'il se trouve dans un bâtiment (+10 % par appel,
     * mort à 100 %), ou réinitialise son état s'il est à l'extérieur.
     */
    public void melt(){
        if(this.getOccupes() != null){
        System.out.println("Le bonhomme de neige fond...");
        indoorDuration -= 10;
        meltingThreshold +=10;
        if (meltingThreshold >= 100){ this.setAlive(false);this.meltingThreshold = 100;}
        }
        else {indoorDuration = 100 ; meltingThreshold  = 0;}}
}
