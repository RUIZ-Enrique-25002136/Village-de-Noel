package Village.JavaFx;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Enclosure;
import Village.Building.Type.Reserve;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.SantaVillage;
import Village.Exceptions.VillageException;
import Village.View.VillageObserver;
import Village.View.VillageView;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.*;

/**
 * Vue graphique JavaFX du Village de Noël implémentant {@link VillageObserver}
 * et {@link VillageView}.
 * <p>
 * Peut être instanciée sans toolkit JavaFX actif pour les tests unitaires,
 * puis attachée à une scène JavaFX via {@link #createRoot(SantaVillage)}.
 * </p>
 */
public class JavaFXView implements VillageObserver, VillageView {

    private boolean uiInitialized = false;
    private SantaVillage village;
    private Building selectedBuilding;
    private Character selectedCharacter;
    private int lastRecordedTick = -1;
    private boolean gameOverOverlayShown = false;

    /**
     * Construit une vue JavaFX initialement détachée de toute scène.
     */
    public JavaFXView() {
    }

    private final Deque<InspectorPanel.TurnLogEntry> logHistory = new ArrayDeque<>();

    private StackPane rootStack;
    private HeaderBar headerBar;
    private VillageMapCanvas mapCanvas;
    private InspectorPanel inspectorPanel;
    private ActionBar actionBar;
    private StackPane toastLayer;
    private StackPane modalLayer;

    private Timeline autoAiTimeline;
    private boolean autoAiActive = false;

    /**
     * Lance l'application graphique JavaFX.
     *
     * @param args arguments de ligne de commande
     */
    public static void launchApp(String... args) {
        Application.launch(VillageFXApp.class, args);
    }

    /**
     * Point d'entrée direct pour lancer l'interface JavaFX.
     *
     * @param args arguments de ligne de commande
     */
    public static void main(String[] args) {
        launchApp(args);
    }

    /**
     * Construit le graphe de scène JavaFX et y attache le modèle {@link SantaVillage}.
     *
     * @param initialVillage le village à afficher
     * @return le nœud racine de la scène
     */
    public Parent createRoot(SantaVillage initialVillage) {
        this.village = initialVillage;
        this.selectedBuilding = findDefaultSelectedBuilding(initialVillage);

        this.mapCanvas = new VillageMapCanvas();
        this.mapCanvas.setOnBuildingSelected(b -> {
            this.selectedBuilding = b;
            this.inspectorPanel.selectTab(0);
            refreshAllUI();
        });

        this.headerBar = new HeaderBar(this::toggleAutoAi, this::resetGame);

        this.inspectorPanel = new InspectorPanel(new InspectorPanel.Callbacks() {
            @Override
            public void onSelectBuilding(Building b) {
                selectedBuilding = b;
                refreshAllUI();
            }

            @Override
            public void onMaintainBuilding(Building b) {
                performMaintain(b);
            }

            @Override
            public void onFeedReserve(Reserve r, Food food, int quantity) {
                performFeed(r, food, quantity);
            }

            @Override
            public void onBoostCharacter(Character c) {
                performBoost(c);
            }

            @Override
            public void onTransferCharacter(Character c) {
                openTransferDialog(c);
            }

            @Override
            public void onSootheWolves() {
                performSootheWolves();
            }
        });

        this.actionBar = new ActionBar(
                this::handleQuickClean,
                this::openFeedDialog,
                this::handleQuickBoost,
                () -> openTransferDialog(selectedCharacter),
                this::performSootheWolves,
                this::performJoke,
                this::performNextTick
        );

        this.toastLayer = new StackPane();
        this.toastLayer.setPickOnBounds(false);
        this.toastLayer.setMouseTransparent(true);
        this.toastLayer.setPadding(new Insets(16, 20, 0, 20));
        this.toastLayer.setVisible(false);

        StackPane mapStack = new StackPane(mapCanvas, toastLayer);

        BorderPane mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("root-pane");
        mainLayout.setTop(headerBar);
        mainLayout.setCenter(mapStack);
        mainLayout.setRight(inspectorPanel);
        mainLayout.setBottom(actionBar);

        this.modalLayer = new StackPane();
        this.modalLayer.getStyleClass().add("overlay-backdrop");
        this.modalLayer.setVisible(false);
        this.modalLayer.setMouseTransparent(true);

        this.rootStack = new StackPane(mainLayout, modalLayer);
        this.uiInitialized = true;

        if (this.village != null) {
            this.village.addObserver(this);
        }
        refreshAllUI();
        return rootStack;
    }

    /**
     * Arrête les animations et boucles en cours lors de la fermeture de la fenêtre.
     */
    public void shutdown() {
        stopAutoAi();
        if (mapCanvas != null) {
            mapCanvas.stopAnimation();
        }
    }

    /**
     * Sélectionne un onglet du panneau d'inspection (0..3).
     *
     * @param index indice de l'onglet
     */
    public void selectInspectorTab(int index) {
        if (uiInitialized && inspectorPanel != null) {
            inspectorPanel.selectTab(index);
        }
    }

    /**
     * Force un rafraîchissement immédiat du canevas de carte.
     */
    public void renderMapNow() {
        if (uiInitialized && mapCanvas != null) {
            mapCanvas.renderNow();
        }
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
     * Met à jour l'interface graphique avec l'état courant du village.
     *
     * @param village le village à afficher
     */
    @Override
    public void render(SantaVillage village) {
        if (!uiInitialized || village == null) {
            return;
        }
        Runnable task = () -> {
            this.village = village;
            refreshAllUI();
            if (village.isGameOver() && !gameOverOverlayShown) {
                gameOverOverlayShown = true;
                stopAutoAi();
                VillageDialogs.showGameOverOverlay(modalLayer, village, this::resetGame);
            }
        };
        if (Platform.isFxApplicationThread()) {
            task.run();
        } else {
            Platform.runLater(task);
        }
    }

    /**
     * Affiche une erreur générique dans l'interface graphique.
     */
    @Override
    public void displayError() {
        displayErrorMessage("Oups ! Même les lutins n'ont pas compris cette commande !");
    }

    /**
     * Affiche un message d'erreur personnalisé dans l'interface graphique.
     *
     * @param message le message d'erreur
     */
    public void displayErrorMessage(String message) {
        if (!uiInitialized) {
            return;
        }
        String text = (message != null && !message.isBlank()) ? message : "Erreur inconnue au Pôle Nord.";
        Runnable task = () -> VillageDialogs.showToast(toastLayer, text, VillageDialogs.ToastKind.ERROR);
        if (Platform.isFxApplicationThread()) {
            task.run();
        } else {
            Platform.runLater(task);
        }
    }

    // =========================================================================
    // Actions du Père Noël & Contrôles
    // =========================================================================

    /**
     * Déclenche l'avancement d'un tour complet de simulation (15 minutes)
     * et affiche une erreur en toast en cas d'exception métier.
     */
    public void performNextTick() {
        if (village == null || village.isGameOver()) {
            return;
        }
        try {
            village.simulateTick();
        } catch (VillageException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    /**
     * Fait raconter une blague de Noël gratuite au Père Noël (1 fois par tour)
     * et déclenche un effet visuel sur la Tour de l'Horloge.
     */
    public void performJoke() {
        if (village == null || village.isGameOver()) {
            return;
        }
        if (village.isJokeUsedThisTurn()) {
            VillageDialogs.showToast(toastLayer, "Le Père Noël a déjà raconté sa blague pour ce tour !", VillageDialogs.ToastKind.INFO);
            return;
        }
        String joke = village.santaTellChristmasJoke();
        Building clock = village.getBuildings().stream()
                .filter(b -> b instanceof Village.Building.Type.ClockTower)
                .findFirst().orElse(selectedBuilding);
        mapCanvas.spawnEffect(clock, VillageMapCanvas.EffectKind.JOKE);
        VillageDialogs.showToast(toastLayer, joke, VillageDialogs.ToastKind.SUCCESS);
        refreshAllUI();
    }

    private void handleQuickClean() {
        if (village == null) return;
        Building target = (selectedBuilding != null && selectedBuilding.needsMaintenance() && selectedBuilding.isOpen())
                ? selectedBuilding
                : village.getBuildings().stream()
                .filter(b -> b.isOpen() && b.needsMaintenance())
                .min(Comparator.comparingInt(b -> b.getCleanliness().getScore()))
                .orElse(selectedBuilding);
        if (target == null || !target.needsMaintenance()) {
            VillageDialogs.showToast(toastLayer, "Tous les bâtiments sont déjà impeccables !", VillageDialogs.ToastKind.INFO);
            return;
        }
        selectedBuilding = target;
        performMaintain(target);
    }

    private void performMaintain(Building b) {
        if (village == null || b == null) return;
        try {
            boolean ok = village.santaMaintainBuilding(b);
            if (ok) {
                mapCanvas.spawnEffect(b, VillageMapCanvas.EffectKind.CLEAN);
                VillageDialogs.showToast(toastLayer, b.getName() + " brille comme un sou neuf !", VillageDialogs.ToastKind.SUCCESS);
                refreshAllUI();
            } else {
                displayErrorMessage("Impossible de nettoyer " + b.getName() + " pour le moment.");
            }
        } catch (VillageException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    private void openFeedDialog() {
        Reserve reserve = findReserve();
        if (reserve == null) {
            displayErrorMessage("Aucune réserve alimentaire trouvée dans le village.");
            return;
        }
        VillageDialogs.showFeedDialog(modalLayer, reserve, (food, qty) -> performFeed(reserve, food, qty));
    }

    private void performFeed(Reserve reserve, Food food, int quantity) {
        if (village == null || reserve == null || food == null) return;
        try {
            boolean ok = village.santaFeedReserve(reserve, food, quantity);
            if (ok) {
                mapCanvas.spawnEffect(reserve, VillageMapCanvas.EffectKind.FEED);
                VillageDialogs.showToast(toastLayer,
                        quantity + "x " + VillageIcons.foodLabel(food) + " livrés dans la Réserve !",
                        VillageDialogs.ToastKind.SUCCESS);
                refreshAllUI();
            } else {
                displayErrorMessage("Livraison impossible (quota d'actions épuisé).");
            }
        } catch (VillageException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    private void handleQuickBoost() {
        if (village == null) return;
        Character target = (selectedCharacter != null && selectedCharacter.isAlive())
                ? selectedCharacter
                : village.getCharacters().stream()
                .filter(Character::isAlive)
                .min(Comparator.comparingInt(Character::getChristmasMagic))
                .orElse(null);
        if (target != null) {
            performBoost(target);
        }
    }

    private void performBoost(Character c) {
        if (village == null || c == null) return;
        selectedCharacter = c;
        inspectorPanel.setSelectedCharacter(c);
        boolean ok = village.santaBoostMagic(c, 25);
        if (ok) {
            mapCanvas.spawnEffect(c.getOccupes(), VillageMapCanvas.EffectKind.BOOST);
            VillageDialogs.showToast(toastLayer, "+25 magie pour " + c.getName() + " !", VillageDialogs.ToastKind.SUCCESS);
            refreshAllUI();
        } else {
            displayErrorMessage("Impossible de booster " + c.getName() + " pour le moment.");
        }
    }

    private void openTransferDialog(Character preselected) {
        if (village == null) return;
        VillageDialogs.showTransferDialog(modalLayer, village, preselected, (c, dest) -> {
            try {
                boolean ok = village.santaTransferCharacter(c, dest);
                if (ok) {
                    selectedCharacter = c;
                    selectedBuilding = dest;
                    mapCanvas.spawnEffect(dest, VillageMapCanvas.EffectKind.TRANSFER);
                    VillageDialogs.showToast(toastLayer, c.getName() + " escorté vers " + dest.getName() + " !",
                            VillageDialogs.ToastKind.SUCCESS);
                    refreshAllUI();
                } else {
                    displayErrorMessage("Transfert impossible.");
                }
            } catch (VillageException e) {
                displayErrorMessage(e.getMessage());
            }
        });
    }

    private void performSootheWolves() {
        if (village == null) return;
        boolean ok = village.santaSootheLycanthropes();
        if (ok) {
            village.getBuildings().stream()
                    .filter(b -> b instanceof Enclosure<?> enc && enc.getCreatureType() == Village.Character.Types.Lycanthrope.class)
                    .forEach(enc -> mapCanvas.spawnEffect(enc, VillageMapCanvas.EffectKind.SOOTHE));
            VillageDialogs.showToast(toastLayer,
                    "Les lycanthropes dégustent des sablés chauds et s'apaisent !",
                    VillageDialogs.ToastKind.SUCCESS);
            refreshAllUI();
        } else {
            displayErrorMessage("Impossible d'apaiser la meute pour le moment.");
        }
    }

    private void toggleAutoAi() {
        if (autoAiActive) {
            stopAutoAi();
        } else {
            startAutoAi();
        }
    }

    private void startAutoAi() {
        if (village == null || village.isGameOver()) {
            headerBar.setAutoAiSelected(false);
            return;
        }
        autoAiActive = true;
        headerBar.setAutoAiSelected(true);
        autoAiTimeline = new Timeline(new KeyFrame(Duration.millis(950), e -> stepAutoAi()));
        autoAiTimeline.setCycleCount(Timeline.INDEFINITE);
        autoAiTimeline.play();
    }

    private void stopAutoAi() {
        autoAiActive = false;
        if (autoAiTimeline != null) {
            autoAiTimeline.stop();
            autoAiTimeline = null;
        }
        if (headerBar != null) {
            headerBar.setAutoAiSelected(false);
        }
    }

    private void stepAutoAi() {
        if (village == null || village.isGameOver()) {
            stopAutoAi();
            return;
        }
        if (!village.isJokeUsedThisTurn()) {
            performJoke();
            return;
        }
        if (village.canSantaAct()) {
            // 1. Nettoyer un bâtiment POOR
            for (Building b : village.getBuildings()) {
                if (b.isOpen() && !(b instanceof Enclosure<?>)
                        && b.getCleanliness() == CleanlinessLevel.POOR && b.needsMaintenance()) {
                    performMaintain(b);
                    return;
                }
            }
            // 2. Ravitailler réserve basse
            Reserve res = findReserve();
            if (res != null && res.getTotalFoodCount() < 15) {
                int amt = Math.min(15, res.getMaxFoodCapacity() - res.getTotalFoodCount());
                if (amt > 0) {
                    performFeed(res, Food.OATMEAL, amt);
                    return;
                }
            }
            // 3. Apaiser loups affamés
            boolean hungryWolves = village.getLycanthropeColony().getAllLycanthropes().stream()
                    .anyMatch(l -> l.isAlive() && l.getHunger() >= 35);
            if (hungryWolves) {
                performSootheWolves();
                return;
            }
            // 4. Booster le plus faible en magie
            Optional<Character> low = village.getCharacters().stream()
                    .filter(Character::isAlive)
                    .filter(c -> c.getChristmasMagic() < 100)
                    .min(Comparator.comparingInt(Character::getChristmasMagic));
            if (low.isPresent()) {
                performBoost(low.get());
                return;
            }
        }
        performNextTick();
    }

    /**
     * Indique si un dialogue modal ou un écran de fin de partie est actuellement affiché.
     *
     * @return {@code true} si la couche modale est visible
     */
    public boolean isModalOpen() {
        return modalLayer != null && modalLayer.isVisible();
    }

    /**
     * Réinitialise la partie avec un nouveau village par défaut.
     */
    public void resetGame() {
        stopAutoAi();
        logHistory.clear();
        lastRecordedTick = -1;
        gameOverOverlayShown = false;
        selectedCharacter = null;
        headerBar.resetDeltaHistory();

        this.village = SantaVillage.createDefaultVillage();
        this.village.addObserver(this);
        this.selectedBuilding = findDefaultSelectedBuilding(this.village);
        refreshAllUI();
        VillageDialogs.showToast(toastLayer, "Nouvelle soirée au Pôle Nord ! Objectif : "
                + village.getVictoryMagicThreshold() + " magie.", VillageDialogs.ToastKind.INFO);
    }

    // =========================================================================
    // Synchronisation interne
    // =========================================================================

    private void refreshAllUI() {
        if (!uiInitialized || village == null) return;
        recordTurnEvents(village);
        headerBar.render(village);
        mapCanvas.updateVillage(village);
        mapCanvas.setSelectedBuilding(selectedBuilding);
        inspectorPanel.render(village, selectedBuilding, new ArrayList<>(logHistory));
        actionBar.render(village, selectedBuilding, village.isJokeUsedThisTurn());
    }

    private void recordTurnEvents(SantaVillage v) {
        int tick = v.getTickCount();
        List<String> events = v.getLastTickEvents();
        if (events.isEmpty() && tick == 0) {
            return;
        }
        if (tick != lastRecordedTick || logHistory.isEmpty()) {
            lastRecordedTick = tick;
            logHistory.addFirst(new InspectorPanel.TurnLogEntry(tick, v.getVillageTime(), new ArrayList<>(events)));
            while (logHistory.size() > 40) {
                logHistory.removeLast();
            }
        } else if (!events.isEmpty()) {
            logHistory.removeFirst();
            logHistory.addFirst(new InspectorPanel.TurnLogEntry(tick, v.getVillageTime(), new ArrayList<>(events)));
        }
    }

    private Reserve findReserve() {
        if (village == null) return null;
        return village.getBuildings().stream()
                .filter(Reserve.class::isInstance)
                .map(Reserve.class::cast)
                .findFirst()
                .orElse(null);
    }

    private Building findDefaultSelectedBuilding(SantaVillage v) {
        if (v == null || v.getBuildings().isEmpty()) return null;
        return v.getBuildings().stream()
                .filter(b -> b instanceof Village.Building.Type.Workshop)
                .findFirst()
                .orElse(v.getBuildings().getFirst());
    }
}
