package Village.Character.Attributes;

import java.util.Random;

/**
 * Aliments disponibles dans le Village de Noël pour nourrir les personnages.
 * <p>
 * Chaque aliment possède une valeur nutritive et indique s'il s'agit d'une friandise.
 * </p>
 */
public enum Food {
    /** Sablé de Noël (valeur nutritive : 10). */
    COOKIE(10, false),
    /** Chocolat chaud réconfortant (valeur nutritive : 15). */
    HOT_CHOCOLATE(15, false),
    /** Guimauve fondante (friandise, valeur nutritive : 20). */
    MARSHMALLOW(20, true),
    /** Porridge hivernal nourrissant (valeur nutritive : 25). */
    OATMEAL(25, false),
    /** Sucre d'orge magique (friandise, valeur nutritive : 100). */
    CANDY_CANE(100, true),
    /** Friandise festive assortie (friandise, valeur nutritive : 30). */
    CANDY(30, true);

    private static final Random r = new Random();
    private final int foodValue;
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
    public static Food randomFood() {
        Food[] valeurs = values();
        return valeurs[r.nextInt(valeurs.length)];
    }

    /**
     * Retourne la valeur nutritive de l'aliment (réduction de faim).
     *
     * @return la valeur nutritive de l'aliment
     */
    public int getFoodValue() {
        return foodValue;
    }

    /**
     * Indique si l'aliment est une friandise.
     *
     * @return {@code true} si l'aliment est une friandise
     */
    public boolean isTreat() {
        return isTreat;
    }
}
