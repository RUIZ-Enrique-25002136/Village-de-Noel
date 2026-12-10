package Village.LycanthropeRessources.Attributes;

/**
 * Rangs hiérarchiques de domination au sein d'une meute de lycanthropes,
 * classés du plus dominant ({@link #ALPHA}) au plus soumis ({@link #OMEGA}).
 */
public enum DominationRank {
    ALPHA("α"),
    BETA("β"),
    GAMMA("γ"),
    DELTA("δ"),
    OMEGA("ω");

    private final String symbol;

    DominationRank(String symbol) {
        this.symbol = symbol;
    }

    /** @return le symbole grec représentant le rang */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Indique si ce rang domine hiérarchiquement un autre rang.
     *
     * @param other le rang comparé
     * @return {@code true} si {@code this} est strictement supérieur à {@code other}
     */
    public boolean dominates(DominationRank other) {
        return other != null && this.ordinal() < other.ordinal();
    }

    /** @return le score numérique utilisé dans le calcul du niveau d'un lycanthrope */
    public int getLevelScore() {
        return values().length - this.ordinal();
    }

    /** @return le rang immédiatement inférieur (plafonné à {@link #OMEGA}) */
    public DominationRank nextLower() {
        DominationRank[] ranks = values();
        int nextIndex = Math.min(this.ordinal() + 1, ranks.length - 1);
        return ranks[nextIndex];
    }

    /** @return le rang immédiatement supérieur (plafonné à {@link #ALPHA}) */
    public DominationRank nextHigher() {
        DominationRank[] ranks = values();
        int prevIndex = Math.max(this.ordinal() - 1, 0);
        return ranks[prevIndex];
    }

    @Override
    public String toString() {
        return symbol;
    }
}
