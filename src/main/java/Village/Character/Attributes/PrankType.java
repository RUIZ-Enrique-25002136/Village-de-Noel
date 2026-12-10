package Village.Character.Attributes;

/**
 * Énumération des types de farces réalisables par un lutin farceur,
 * avec leur impact sur la magie de Noël.
 */
public enum PrankType {
    /** Lait magique coloré (+1 magie). */
    MAGIC_MILK(1, "lait magique"),
    /** Soupe de chaussettes (+2 magie). */
    SOCK_SOUP(2, "soupe de chaussettes"),
    /** Papier toilette déroulé (+2 magie). */
    UNROLLED_TOILET_PAPER(2, "papier toilette roulé"),
    /** Yeux remuants collés partout (+3 magie). */
    GOOGLY_EYES(3, "yeux remuants"),
    /** Tyrolienne improvisée dans l'atelier (+3 magie). */
    ZIPLINE(3, "tyrolienne");

    private final int magicValue;
    private final String prankName;

    PrankType(int magicValue, String prankName) {
        this.magicValue = magicValue;
        this.prankName = prankName;
    }

    /**
     * Retourne l'amplitude de variation de magie induite par la farce.
     *
     * @return l'amplitude de variation de magie induite par la farce
     */
    public int getMagicValue() {
        return magicValue;
    }

    /**
     * Retourne le nom descriptif de la farce.
     *
     * @return le nom descriptif de la farce
     */
    public String getPrankName() {
        return prankName;
    }
}
