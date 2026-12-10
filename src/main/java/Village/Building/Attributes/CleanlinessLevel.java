package Village.Building.Attributes;

/**
 * Énumération représentant les niveaux de propreté d'un bâtiment.
 */
public enum CleanlinessLevel {
    /** Propreté insuffisante nécessitant impérativement une maintenance. */
    POOR(0,"Poor"),
    /** Propreté correcte mais déjà dégradée (maintenance recommandée). */
    FAIR(1,"Fair"),
    /** Propreté optimale. */
    GOOD(2, "Good");

    private final String label;
    private final int score;

    CleanlinessLevel(int score, String label) {
        this.score = score;
        this.label = label;
    }

    /**
     * Retourne le libellé lisible du niveau de propreté.
     *
     * @return le libellé lisible du niveau de propreté
     */
    public String getLabel() {
        return label;
    }

    /**
     * Retourne le score numérique associé (0 à 2).
     *
     * @return le score numérique associé (0 à 2)
     */
    public int getScore() {
        return score;
    }

    /**
     * Indique si le niveau actuel requiert un entretien.
     *
     * @return {@code true} si le niveau est différent de {@link #GOOD}
     */
    public boolean needsMaintenance(){
        return this != GOOD;
    }

    /**
     * Retourne le niveau immédiatement inférieur après une dégradation.
     *
     * @return {@link #FAIR} depuis {@link #GOOD}, sinon {@link #POOR}
     */
    public CleanlinessLevel deteriorate(){
        return switch (this){
            case GOOD -> FAIR;
            case FAIR,POOR -> POOR;
        };
    }

    @Override
    public String toString() {
        return "CleanlinessLevel{" +
                "label='" + label + '\'' +
                ", score=" + score +
                '}';
    }
}
