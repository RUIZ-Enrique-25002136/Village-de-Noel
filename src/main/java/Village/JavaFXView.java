package Village;

/**
 * Vue graphique JavaFX du Village de Noël implémentant {@link VillageObserver}
 * et {@link VillageView}.
 * <p>
 * Squelette d'architecture destiné au rendu graphique du village.
 * </p>
 */
public class JavaFXView implements VillageObserver,VillageView{
    /**
     * Réagit à une notification de mise à jour du village.
     *
     * @param village le village mis à jour
     */
    @Override
    public void onVillageUpdated(SantaVillage village) {

    }

    /**
     * Met à jour l'interface graphique avec l'état courant du village.
     *
     * @param village le village à afficher
     */
    @Override
    public void render(SantaVillage village) {

    }

    /**
     * Affiche une erreur dans l'interface graphique.
     */
    @Override
    public void displayError() {

    }
}
