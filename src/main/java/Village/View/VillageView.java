package Village.View;

import Village.SantaVillage;

/**
 * Interface commune aux vues du Village de Noël (console ou graphique).
 */
public interface VillageView {
    /**
     * Effectue le rendu de l'état courant du village.
     *
     * @param village le village à représenter
     */
    void render(SantaVillage village);

    /**
     * Affiche une notification d'erreur à l'utilisateur.
     */
    void displayError();
}
