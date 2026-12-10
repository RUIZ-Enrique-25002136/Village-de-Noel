package Village.Character.Attributes;

/**
 * Énumération représentant le genre des personnages du village.
 */
public enum Gender {
    /** Genre masculin. */
    MALE("M"),
    /** Genre féminin. */
    FEMALE("F"),
    /** Genre non-binaire. */
    NON_BINARY("N-B");

    private final String sex;

    Gender(String sex) {
        this.sex = sex;
    }

    /**
     * Retourne le libellé abrégé associé au genre.
     *
     * @return le libellé abrégé associé au genre
     */
    public String getSex() {
        return sex;
    }
}
