package Village;

/**
 * Vue console du Village de Noël implémentant les contrats {@link VillageView}
 * et {@link VillageObserver}.
 * <p>
 * Squelette d'architecture destiné à l'affichage textuel de l'état du village.
 * </p>
 */
public class ConsoleView implements VillageView,VillageObserver {
    /**
     * Réagit à une notification de mise à jour du village.
     *
     * @param village le village mis à jour
     */
    @Override
    public void onVillageUpdated(SantaVillage village) {

    }

    /**
     * Affiche l'état courant du village dans la console.
     *
     * @param village le village à afficher
     */
    @Override
    public void render(SantaVillage village) {

    }

    /**
     * Affiche un message d'erreur sur la sortie console.
     */
    @Override
    public void displayError() {

    }
}
