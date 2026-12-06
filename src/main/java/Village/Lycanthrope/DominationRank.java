package Village.Lycanthrope;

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

    public String getSymbol() {
        return symbol;
    }

    public boolean dominates(DominationRank other) {
        return other != null && this.ordinal() < other.ordinal();
    }

    public int getLevelScore() {
        return values().length - this.ordinal();
    }

    public DominationRank nextLower() {
        DominationRank[] ranks = values();
        int nextIndex = Math.min(this.ordinal() + 1, ranks.length - 1);
        return ranks[nextIndex];
    }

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
