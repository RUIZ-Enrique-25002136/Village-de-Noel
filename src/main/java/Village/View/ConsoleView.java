package Village.View;

import Village.*;
import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Reserve;
import Village.LycanthropeRessources.Colony;
import Village.LycanthropeRessources.Pack;
import Village.Ressources.ChristmasHumor;
import Village.Simulation.SimulationState;

import java.util.List;

/**
 * Vue console du Village de Noël implémentant les contrats {@link VillageView}
 * et {@link VillageObserver}.
 * <p>
 * Affiche un tableau de bord lisible et humoristique : heure de la Tour de l'Horloge,
 * jauge de magie de Noël, état des bâtiments, colonie de lycanthropes et journal des événements.
 * </p>
 */
public class ConsoleView implements VillageView, VillageObserver {

    /**
     * Construit une vue console prête à afficher l'état du village.
     */
    public ConsoleView() {
    }

    /**
     * Réagit à une notification de mise à jour du village.
     *
     * @param village le village mis à jour
     */
    @Override
    public void onVillageUpdated(SantaVillage village) {
        render(village);
    }

    /**
     * Affiche l'état courant du village dans la console.
     *
     * @param village le village à afficher
     */
    @Override
    public void render(SantaVillage village) {
        if (village == null) {
            return;
        }
        int totalMagic = village.getTotalMagic();
        int victory = village.getVictoryMagicThreshold();
        int defeat = village.getDefeatMagicThreshold();

        IO.println("\n======================================================================");
        IO.println("🎄 TOUR " + village.getTickCount()
                + " | 🕰️ Tour de l'Horloge : " + village.getVillageTime()
                + " | 🎅 Actions : " + village.getSantaActionsLeft() + "/3"
                + " | État : " + village.getState().getLabel());
        IO.println("✨ Magie du village : " + formatMagicBar(totalMagic, victory, defeat)
                + " (" + totalMagic + " / " + victory + ", défaite <= " + defeat + ")");

        List<Building> buildings = village.getBuildings();
        if (!buildings.isEmpty()) {
            IO.println("🏠 Bâtiments (" + buildings.size() + ") :");
            for (Building b : buildings) {
                String badge = cleanlinessBadge(b.getCleanliness());
                String extra = (b instanceof Reserve r)
                        ? " [stock: " + r.getTotalFoodCount() + "/" + r.getMaxFoodCapacity() + "]"
                        : " [" + b.getOccupantsCount() + "/" + b.getCapacity() + " occ.]";
                IO.println("   " + badge + " " + b.getName() + extra);
            }
        }

        Colony colony = village.getLycanthropeColony();
        if (!colony.getAllLycanthropes().isEmpty()) {
            IO.println("🐺 Colonie « " + colony.getName() + " » : "
                    + colony.getPackCount() + " meute(s), "
                    + colony.getSolitaryLycanthropes().size() + " solitaire(s), "
                    + colony.getAllLycanthropes().size() + " loups actifs"
                    + (colony.isMatingSeason() ? " [🌕 SAISON DES AMOURS !]" : ""));
            for (Pack pack : colony.getPacks()) {
                String alphaInfo = pack.getAlphaCouple() != null
                        ? pack.getAlphaCouple().toString()
                        : "Sans couple α";
                IO.println("   • " + pack.getName() + " (" + pack.getMembers().size() + " membres) — " + alphaInfo);
            }
        }

        List<String> events = village.getLastTickEvents();
        if (!events.isEmpty()) {
            IO.println("📜 Journal du tour :");
            for (String event : events) {
                IO.println("   " + event);
            }
        }
        IO.println("======================================================================");

        if (village.getState() == SimulationState.VICTORY) {
            IO.println(ChristmasHumor.victoryBanner(totalMagic, village.getTickCount(), village.getVillageTime()));
        } else if (village.getState() == SimulationState.DEFEAT) {
            IO.println(ChristmasHumor.defeatBanner(totalMagic, village.getTickCount(), village.getVillageTime()));
        }
    }

    /**
     * Affiche un message d'erreur générique sur la sortie console.
     */
    @Override
    public void displayError() {
        displayErrorMessage("❌ Oups ! Même les lutins n'ont pas compris cette commande !");
    }

    /**
     * Affiche un message d'erreur personnalisé sur la sortie console.
     *
     * @param message le message d'erreur à afficher
     */
    public void displayErrorMessage(String message) {
        IO.println("⚠️ " + (message != null ? message : "Erreur inconnue au Pôle Nord."));
    }

    private String formatMagicBar(int current, int victory, int defeat) {
        int slots = 20;
        double ratio = Math.clamp((double) current / Math.max(1, victory), 0.0, 1.0);
        int filled = (int) Math.round(ratio * slots);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < slots; i++) {
            if (i < filled) {
                sb.append(current <= defeat ? '!' : '█');
            } else {
                sb.append('░');
            }
        }
        sb.append(']');
        return sb.toString();
    }

    private String cleanlinessBadge(CleanlinessLevel level) {
        return switch (level) {
            case GOOD -> "🟢";
            case FAIR -> "🟡";
            case POOR -> "🔴";
        };
    }
}
