package Village.LycanthropeRessources.Attributes;

/**
 * Énumération des types de hurlements qu'un lycanthrope peut émettre.
 */
public enum HowlType {
    /** Hurlement d'appartenance à la meute. */
    PACK_BELONGING("Pack belonging"),
    /** Hurlement de défi ou d'affirmation de domination. */
    DOMINATION("Domination"),
    /** Hurlement de soumission après une défaite. */
    SUBMISSION("Submission"),
    /** Hurlement d'agression envers un adversaire. */
    AGGRESSION("Aggression");

    private final String label;

    HowlType(String label) {
        this.label = label;
    }

    /**
     * Retourne le libellé descriptif du type de hurlement.
     *
     * @return le libellé descriptif du type de hurlement
     */
    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
