package Village.LycanthropeRessources.Attributes;


/**
 * Catégories d'âge d'un lycanthrope déterminant son aptitude à intégrer un couple alpha
 * et sa progression de force.
 */
public enum AgeCategory {
    YOUNG("young"),
    ADULT("adult"),
    OLD("old");

    private final String label;

    AgeCategory(String label) {
        this.label = label;
    }

    /** @return le libellé textuel de la catégorie d'âge */
    public String getLabel() {
        return label;
    }

    /**
     * Détermine la catégorie d'âge à partir d'un âge numérique :
     * {@code < 3} -> {@link #YOUNG}, {@code 3..10} -> {@link #ADULT}, {@code > 10} -> {@link #OLD}.
     *
     * @param age âge en années
     * @return la catégorie d'âge correspondante
     */
    public static AgeCategory fromAge(int age) {
        if (age < 3) {
            return YOUNG;
        }
        if (age <= 10) {
            return ADULT;
        }
        return OLD;
    }

    /** @return la catégorie d'âge suivante dans le cycle de vie */
    public AgeCategory next() {
        return switch (this) {
            case YOUNG -> ADULT;
            case ADULT, OLD -> OLD;
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
