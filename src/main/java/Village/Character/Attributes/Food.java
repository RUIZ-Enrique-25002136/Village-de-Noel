package Village.Character.Attributes;

import java.util.Random;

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
    public static Food randomFood(){
        Food[] valeurs = values();
        return valeurs[r.nextInt(valeurs.length)];

    }
    public int getFoodValue(){
        return foodValue;
    }
    public boolean isTreat(){
        return isTreat;
    }
}
