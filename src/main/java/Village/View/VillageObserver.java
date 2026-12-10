package Village.View;

import Village.SantaVillage;

/**
 * Contrat d'observateur notifié à chaque évolution de l'état du {@link SantaVillage}.
 */
public interface VillageObserver {
    /**
     * Méthode appelée lorsque le village observé a été mis à jour.
     *
     * @param village l'instance du village mise à jour
     */
    void onVillageUpdated(SantaVillage village);
}
