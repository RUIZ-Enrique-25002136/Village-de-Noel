package Village.LycanthropeRessources.Attributes;

/**
 * Rangs hiérarchiques de domination au sein d'une meute de lycanthropes,
 * classés du plus dominant ({@link #ALPHA}) au plus soumis ({@link #OMEGA}).
 */
public enum DominationRank {
    /** Rang suprême du couple alpha. */
    ALPHA("α"),
    /** Rang de lieutenant juste sous les alphas. */
    BETA("β"),
    /** Rang intermédiaire de la meute. */
    GAMMA("γ"),
    /** Rang subalterne (attribué par défaut aux jeunes). */
    DELTA("δ"),
    /** Rang le plus bas, souffre-douleur de la meute. */
    OMEGA("ω");

    private final String symbol;

    DominationRank(String symbol) {
        this.symbol = symbol;
    }

    /**
     * Retourne le symbole grec représentant le rang.
     *
     * @return le symbole grec représentant le rang
     */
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

    /**
     * Retourne le score numérique utilisé dans le calcul du niveau d'un lycanthrope.
     *
     * @return le score numérique du rang
     */
    public int getLevelScore() {
        return values().length - this.ordinal();
    }

    /**
     * Retourne le rang immédiatement inférieur (plafonné à {@link #OMEGA}).
     *
     * @return le rang immédiatement inférieur
     */
    public DominationRank nextLower() {
        DominationRank[] ranks = values();
        int nextIndex = Math.min(this.ordinal() + 1, ranks.length - 1);
        return ranks[nextIndex];
    }

    /**
     * Retourne le rang immédiatement supérieur (plafonné à {@link #ALPHA}).
     *
     * @return le rang immédiatement supérieur
     */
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
