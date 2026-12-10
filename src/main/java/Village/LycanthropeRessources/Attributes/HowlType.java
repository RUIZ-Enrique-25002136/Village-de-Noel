package Village.LycanthropeRessources.Attributes;

/**
 * Énumération des types de hurlements qu'un lycanthrope peut émettre.
 */
public enum HowlType {
    PACK_BELONGING("Pack belonging"),
    DOMINATION("Domination"),
    SUBMISSION("Submission"),
    AGGRESSION("Aggression");

    private final String label;

    HowlType(String label) {
        this.label = label;
    }

    /** @return le libellé descriptif du type de hurlement */
    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
