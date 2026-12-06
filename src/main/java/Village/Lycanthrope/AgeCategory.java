package Village.Lycanthrope;


public enum AgeCategory {
    YOUNG("young"),
    ADULT("adult"),
    OLD("old");

    private final String label;

    AgeCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static AgeCategory fromAge(int age) {
        if (age < 3) {
            return YOUNG;
        }
        if (age <= 10) {
            return ADULT;
        }
        return OLD;
    }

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
