package Village.Character.Attributes;

/**
 * Énumération représentant le genre des personnages du village.
 */
public enum Gender {
    MALE("M"),
    FEMALE("F"),
    NON_BINARY("N-B");
    private final String sex;

    Gender(String sex){
        this.sex = sex;
    }

    /** @return le libellé abrégé associé au genre */
    public String getSex(){
        return sex;
    }

}
