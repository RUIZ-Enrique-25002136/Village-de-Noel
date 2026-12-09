package Village.Character.Attributes;

import java.util.Random;

/**
 * Aliments disponibles dans le Village de Noël pour nourrir les personnages.
 * <p>
 * Chaque aliment possède une valeur nutritive et indique s'il s'agit d'une friandise.
 * </p>
 */
public enum Food {
    COOKIE(10,false),
    HOT_CHOCOLATE(15,false),
    MARSHMALLOW(20,true),
    OATMEAL(25,false),
    CANDY_CANE(100,true),
    CANDY(30,true);
    private final int foodValue;
    private static final Random r = new Random();

    private final boolean isTreat;
    Food(int foodValue, boolean isTreat) {
        this.foodValue = foodValue;
        this.isTreat = isTreat;
    }
    /**
     * Tire aléatoirement un aliment parmi les valeurs de l'énumération.
     *
     * @return un aliment choisi aléatoirement
     */
    public static Food randomFood(){
        Food[] valeurs = values();
        return valeurs[r.nextInt(valeurs.length)];

    }
    /** @return la valeur nutritive de l'aliment (réduction de faim) */
    public int getFoodValue(){
        return foodValue;
    }
    /** @return {@code true} si l'aliment est une friandise */
    public boolean isTreat(){
        return isTreat;
    }
}
