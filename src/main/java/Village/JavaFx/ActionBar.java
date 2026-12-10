package Village.JavaFx;

import Village.Building.Building;
import Village.SantaVillage;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/**
 * Barre d'actions inférieure permettant au Père Noël de déclencher
 * rapidement ses actions (nettoyer, ravitailler, booster, transférer,
 * apaiser les loups, raconter une blague, passer au tour suivant).
 */
public final class ActionBar extends HBox {

    private final Button cleanBtn = new Button("Nettoyer");
    private final Button feedBtn = new Button("Ravitailler");
    private final Button boostBtn = new Button("Booster +25");
    private final Button transferBtn = new Button("Transférer");
    private final Button sootheBtn = new Button("Apaiser loups");
    private final Button jokeBtn = new Button("Blague (gratuit)");
    private final Button nextTickBtn = new Button("Tour suivant");

    /**
     * Construit la barre d'actions inférieure et relie chaque bouton à son gestionnaire.
     *
     * @param onClean    action de nettoyage rapide d'un bâtiment
     * @param onFeed     action d'ouverture du dialogue de ravitaillement
     * @param onBoost    action de boost de magie (+25)
     * @param onTransfer action d'ouverture du dialogue de transfert
     * @param onSoothe   action d'apaisement des lycanthropes
     * @param onJoke     action pour raconter une blague de Noël
     * @param onNextTick action de passage au tour suivant
     */
    public ActionBar(
            Runnable onClean,
            Runnable onFeed,
            Runnable onBoost,
            Runnable onTransfer,
            Runnable onSoothe,
            Runnable onJoke,
            Runnable onNextTick) {
        getStyleClass().add("action-bar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(9);

        configureBtn(cleanBtn, "btn-action", VillageIcons.ActionKind.CLEAN, Color.web("#7fd8ff"),
                "Nettoyer le bâtiment sélectionné (ou le plus sale) — 1 action", onClean);
        configureBtn(feedBtn, "btn-gold", VillageIcons.ActionKind.FEED, Color.web("#ffd97d"),
                "Approvisionner la Réserve alimentaire — 1 action", onFeed);
        configureBtn(boostBtn, "btn-gold", VillageIcons.ActionKind.BOOST, Color.web("#ffd97d"),
                "Booster la magie d'un habitant (+25) — 1 action", onBoost);
        configureBtn(transferBtn, "btn-action", VillageIcons.ActionKind.TRANSFER, Color.web("#7fd8ff"),
                "Escorter un habitant vers un autre bâtiment — 1 action", onTransfer);
        configureBtn(sootheBtn, "btn-violet", VillageIcons.ActionKind.SOOTHE, Color.web("#c4b5fd"),
                "Apaiser toute la colonie de lycanthropes aux sablés — 1 action", onSoothe);
        configureBtn(jokeBtn, "btn-emerald", VillageIcons.ActionKind.JOKE, Color.web("#6ff0bc"),
                "Raconter une blague de Noël (+5 magie, 1x/tour, gratuit) [J]", onJoke);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        configureBtn(nextTickBtn, "btn-primary", VillageIcons.ActionKind.NEXT_TICK, Color.web("#fffaf0"),
                "Faire avancer le village de 15 minutes [Espace]", onNextTick);

        getChildren().addAll(cleanBtn, feedBtn, boostBtn, transferBtn, sootheBtn, jokeBtn, spacer, nextTickBtn);
    }

    private void configureBtn(
            Button btn,
            String styleClass,
            VillageIcons.ActionKind iconKind,
            Color iconColor,
            String tooltip,
            Runnable action) {
        btn.getStyleClass().add(styleClass);
        btn.setGraphic(VillageIcons.createActionIcon(iconKind, 15, iconColor));
        btn.setGraphicTextGap(7);
        btn.setTooltip(new Tooltip(tooltip));
        btn.setOnAction(e -> {
            if (action != null) action.run();
        });
    }

    /**
     * Met à jour l'état d'activation des boutons selon l'état du village et le quota d'actions.
     *
     * @param village          le modèle du village
     * @param selectedBuilding le bâtiment actuellement sélectionné sur la carte
     * @param jokeUsedThisTurn {@code true} si la blague gratuite du tour a déjà été utilisée
     */
    public void render(SantaVillage village, Building selectedBuilding, boolean jokeUsedThisTurn) {
        if (village == null) return;
        boolean gameOver = village.isGameOver();
        boolean canAct = !gameOver && village.canSantaAct();

        boolean anyNeedsClean = village.getBuildings().stream()
                .anyMatch(b -> b.isOpen() && b.needsMaintenance());
        boolean selectedCanClean = selectedBuilding != null && selectedBuilding.isOpen() && selectedBuilding.needsMaintenance();
        cleanBtn.setDisable(!canAct || (!anyNeedsClean && !selectedCanClean));
        feedBtn.setDisable(!canAct);
        boostBtn.setDisable(!canAct || village.getCharacters().isEmpty());
        transferBtn.setDisable(!canAct || village.getCharacters().isEmpty());
        sootheBtn.setDisable(!canAct || village.getLycanthropeColony().getAllLycanthropes().isEmpty());
        jokeBtn.setDisable(gameOver || jokeUsedThisTurn);
        nextTickBtn.setDisable(gameOver);
    }
}
