package Village.Simulation;

/**
 * Représente l'état courant de la simulation du Village de Noël.
 */
public enum SimulationState {
    /** La simulation est en cours. */
    RUNNING("En cours"),
    /** La magie de Noël a atteint le seuil requis : la tournée du Père Noël décolle ! */
    VICTORY("Victoire — La tournée du Père Noël décolle !"),
    /** La magie de Noël est tombée trop bas (ou tous les habitants ont péri). */
    DEFEAT("Défaite — La magie de Noël s'est éteinte...");

    private final String label;

    SimulationState(String label) {
        this.label = label;
    }

    /**
     * Retourne le libellé descriptif de l'état.
     *
     * @return le libellé lisible en français
     */
    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
