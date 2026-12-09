package Village.Character.Attributes;

/**
 * Énumération des types de farces réalisables par un lutin farceur,
 * avec leur impact sur la magie de Noël.
 */
public enum PrankType {
    MAGIC_MILK(1,"lait magique"),
    SOCK_SOUP(2, "soupe de chaussettes"),
    UNROLLED_TOILET_PAPER(2, "papier toilette roulé"),
    GOOGLY_EYES(3,"yeux remuants"),
    ZIPLINE(3,"tyrolienne");
    private final int magicValue;
    private final String prankName;
    PrankType(int magicValue,String prankName){
        this.magicValue = magicValue;
        this.prankName = prankName;
    }

    /** @return l'amplitude de variation de magie induite par la farce */
    public int getMagicValue() {
        return magicValue;
    }

    /** @return le nom descriptif de la farce */
    public String getPrankName() {
        return prankName;
    }
}