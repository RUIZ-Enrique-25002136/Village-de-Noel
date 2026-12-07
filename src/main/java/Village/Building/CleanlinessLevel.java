package Village.Building;

public enum CleanlinessLevel {
    POOR(0,"Poor"),
    FAIR(1,"Fair"),
    GOOD(2,"GOOD");

    private final String label;
    private final int score;

    CleanlinessLevel(int score, String label) {
        this.score = score;
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public int getScore() {
        return score;
    }
    public boolean needsMaintenace(){
        return this != GOOD;
    }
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
