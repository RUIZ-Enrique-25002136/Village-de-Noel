package Village.JavaFx;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Reserve;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.Character.Types.*;
<<<<<<< HEAD:src/main/java/Village/JavaFx/InspectorPanel.java
import Village.LycanthropeRessources.AlphaCouple;
import Village.LycanthropeRessources.Colony;
import Village.LycanthropeRessources.Attributes.DominationRank;
import Village.LycanthropeRessources.Pack;
=======
import Village.CharacterSortCriteria;
import Village.Lycanthrope.AlphaCouple;
import Village.Lycanthrope.Colony;
import Village.Lycanthrope.DominationRank;
import Village.Lycanthrope.Pack;
>>>>>>> cfc9007 (refactor: revue de code, Javadoc complète et livraison format Eclipse):src/main/java/Village/fx/InspectorPanel.java
import Village.SantaVillage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.*;

/**
 * Panneau latéral d'inspection à 4 onglets en pilules :
 * Bâtiment, Habitants, Colonie (Lycanthropes) et Journal des événements.
 */
public final class InspectorPanel extends VBox {

    /**
     * Contrats de rappel utilisés par le panneau d'inspection pour déclencher les actions
     * sur le contrôleur JavaFX.
     */
    public interface Callbacks {
        /**
         * Sélectionne un bâtiment dans la vue.
         *
         * @param b bâtiment sélectionné
         */
        void onSelectBuilding(Building b);

        /**
         * Déclenche le nettoyage du bâtiment indiqué.
         *
         * @param b bâtiment à entretenir
         */
        void onMaintainBuilding(Building b);

        /**
         * Approvisionne une réserve alimentaire.
         *
         * @param r        réserve cible
         * @param food     aliment à livrer
         * @param quantity quantité à ajouter
         */
        void onFeedReserve(Reserve r, Food food, int quantity);

        /**
         * Augmente la magie de Noël d'un personnage.
         *
         * @param c personnage bénéficiaire
         */
        void onBoostCharacter(Character c);

        /**
         * Ouvre la fenêtre de transfert pour un personnage.
         *
         * @param c personnage à déplacer
         */
        void onTransferCharacter(Character c);

        /**
         * Apaise l'ensemble de la colonie de lycanthropes.
         */
        void onSootheWolves();
    }

    /**
     * Entrée immuable du journal d'un tour de simulation.
     *
     * @param tick   numéro du tour
     * @param time   heure affichée par la Tour de l'Horloge
     * @param events liste des événements survenus durant ce tour
     */
    public record TurnLogEntry(int tick, String time, List<String> events) {
    }

    private enum CharacterFilter {
        ALL("Tous"),
        ELVES("Lutins"),
        VILLAGERS("Enfants & Esprits"),
        REINDEER("Rennes"),
        WOLVES("Loups"),
        OUTSIDE("Dehors");

        final String label;
        CharacterFilter(String label) { this.label = label; }
    }

    private enum CharacterSort {
        MAGIC_ASC("Magie ↑"),
        HUNGER_DESC("Faim ↓"),
        FATIGUE_DESC("Fatigue ↓"),
        NAME_ASC("Nom A-Z");

        final String label;
        CharacterSort(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private final Callbacks callbacks;
    private final Button[] tabButtons = new Button[4];
    private final ScrollPane scrollPane = new ScrollPane();
    private final VBox contentBox = new VBox(10);

    private int activeTab = 0;
    private CharacterFilter activeFilter = CharacterFilter.ALL;
    private CharacterSort activeSort = CharacterSort.MAGIC_ASC;
    private Food quickFood = Food.OATMEAL;

    private SantaVillage village;
    private Building selectedBuilding;
    private Character selectedCharacter;
    private List<TurnLogEntry> logHistory = Collections.emptyList();

    /**
     * Construit le panneau latéral d'inspection avec ses 4 onglets.
     *
     * @param callbacks gestionnaires d'actions utilisateur
     */
    public InspectorPanel(Callbacks callbacks) {
        this.callbacks = callbacks;
        getStyleClass().add("inspector-panel");
        setPrefWidth(392);
        setMinWidth(350);
        setMaxWidth(420);
        setSpacing(10);

        HBox tabBar = new HBox(4);
        tabBar.getStyleClass().add("pill-tab-bar");
        tabBar.setAlignment(Pos.CENTER);
        String[] tabNames = {"Bâtiment", "Habitants", "Colonie", "Journal"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button btn = new Button(tabNames[i]);
            btn.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btn, Priority.ALWAYS);
            btn.setOnAction(e -> selectTab(idx));
            tabButtons[i] = btn;
            tabBar.getChildren().add(btn);
        }

        contentBox.setPadding(new Insets(2, 4, 12, 2));
        scrollPane.setContent(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(tabBar, scrollPane);
        updateTabStyles();
    }

    /**
     * Active l'onglet correspondant à l'indice spécifié (0 à 3) et reconstruit son contenu.
     *
     * @param index indice de l'onglet cible
     */
    public void selectTab(int index) {
        if (index >= 0 && index < 4) {
            this.activeTab = index;
            updateTabStyles();
            rebuildContent();
        }
    }

    /**
     * Mémorise le personnage sélectionné afin de le mettre en évidence dans les listes.
     *
     * @param selectedCharacter le personnage sélectionné (ou {@code null})
     */
    public void setSelectedCharacter(Character selectedCharacter) {
        this.selectedCharacter = selectedCharacter;
    }

    /**
     * Met à jour les données affichées dans l'onglet actif du panneau d'inspection.
     *
     * @param village          modèle du village
     * @param selectedBuilding bâtiment sélectionné sur la carte
     * @param logHistory       historique des tours pour l'onglet Journal
     */
    public void render(SantaVillage village, Building selectedBuilding, List<TurnLogEntry> logHistory) {
        this.village = village;
        this.selectedBuilding = selectedBuilding;
        this.logHistory = logHistory != null ? logHistory : Collections.emptyList();
        rebuildContent();
    }

    private void updateTabStyles() {
        for (int i = 0; i < 4; i++) {
            tabButtons[i].getStyleClass().removeAll("pill-tab", "pill-tab-active");
            tabButtons[i].getStyleClass().add(i == activeTab ? "pill-tab-active" : "pill-tab");
        }
    }

    private void rebuildContent() {
        contentBox.getChildren().clear();
        if (village == null) return;

        switch (activeTab) {
            case 0 -> buildBuildingTab();
            case 1 -> buildCharactersTab();
            case 2 -> buildColonyTab();
            case 3 -> buildJournalTab();
        }
    }

    // =========================================================================
    // Onglet 0 : Bâtiment
    // =========================================================================

    private void buildBuildingTab() {
        Building target = selectedBuilding;
        if (target == null && !village.getBuildings().isEmpty()) {
            target = village.getBuildings().getFirst();
        }
        if (target == null) {
            contentBox.getChildren().add(new Label("Aucun bâtiment dans le village."));
            return;
        }
        final Building b = target;
        boolean canAct = !village.isGameOver() && village.canSantaAct();

        VBox card = new VBox(10);
        card.getStyleClass().add("selected-card");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleCol = new VBox(2);
        Label nameLbl = new Label(b.getName());
        nameLbl.getStyleClass().add("label-heading");
        nameLbl.setWrapText(true);
        Label catLbl = new Label(VillageIcons.buildingCategoryLabel(b) + " • " + String.format("%.0f m²", b.getArea()));
        catLbl.getStyleClass().add("label-muted");
        titleCol.getChildren().addAll(nameLbl, catLbl);
        HBox.setHgrow(titleCol, Priority.ALWAYS);
        header.getChildren().addAll(VillageIcons.createBuildingIcon(b, 40), titleCol);

        HBox statusRow = new HBox(8);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        Label openBadge = new Label(b.isOpen() ? "Ouvert" : "Fermé");
        openBadge.getStyleClass().addAll("badge-pill", b.isOpen() ? "badge-cyan" : "badge-gold");

        Label cleanBadge = new Label(VillageIcons.cleanlinessLabel(b.getCleanliness()));
        cleanBadge.getStyleClass().addAll("badge-pill", cleanlinessStyle(b.getCleanliness()));

        Label capBadge = new Label(b instanceof Reserve r
                ? "Stock " + r.getTotalFoodCount() + "/" + r.getMaxFoodCapacity()
                : "Occ. " + b.getOccupantsCount() + "/" + b.getCapacity());
        capBadge.getStyleClass().addAll("badge-pill", "badge-gold");
        statusRow.getChildren().addAll(openBadge, cleanBadge, capBadge);

        card.getChildren().addAll(header, statusRow);

        if (b.needsMaintenance()) {
            Button cleanBtn = new Button("Nettoyer ce bâtiment (1 action)");
            cleanBtn.getStyleClass().add("btn-action");
            cleanBtn.setMaxWidth(Double.MAX_VALUE);
            cleanBtn.setGraphic(VillageIcons.createActionIcon(VillageIcons.ActionKind.CLEAN, 14, Color.web("#7fd8ff")));
            cleanBtn.setDisable(!canAct || !b.isOpen());
            cleanBtn.setOnAction(e -> callbacks.onMaintainBuilding(b));
            card.getChildren().add(cleanBtn);
        }

        contentBox.getChildren().add(card);

        // Si c'est une Réserve : afficher le stock détaillé + ravitaillement rapide
        if (b instanceof Reserve res) {
            VBox stockCard = new VBox(8);
            stockCard.getStyleClass().add("glass-card");
            Label stockTitle = new Label("PROVISIONS DE LA RÉSERVE");
            stockTitle.getStyleClass().add("label-section");
            stockCard.getChildren().add(stockTitle);

            for (Food f : Food.values()) {
                int qty = res.getFoodQuantity(f);
                HBox row = new HBox(8);
                row.setAlignment(Pos.CENTER_LEFT);
                Label fn = new Label(VillageIcons.foodLabel(f));
                fn.setPrefWidth(145);
                fn.setStyle("-fx-font-size: 12px;");
                ProgressBar bar = new ProgressBar(Math.min(1.0, qty / 40.0));
                bar.getStyleClass().add("stat-bar-magic");
                HBox.setHgrow(bar, Priority.ALWAYS);
                Label qLbl = new Label(String.valueOf(qty));
                qLbl.getStyleClass().add("mono-text");
                qLbl.setMinWidth(28);
                qLbl.setAlignment(Pos.CENTER_RIGHT);
                row.getChildren().addAll(fn, bar, qLbl);
                stockCard.getChildren().add(row);
            }

            HBox restockRow = new HBox(8);
            restockRow.setAlignment(Pos.CENTER_LEFT);
            ComboBox<Food> foodCombo = new ComboBox<>();
            foodCombo.getItems().addAll(Food.values());
            foodCombo.setValue(quickFood);
            foodCombo.setCellFactory(lv -> new ListCell<>() {
                @Override protected void updateItem(Food item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : VillageIcons.foodLabel(item));
                }
            });
            foodCombo.setButtonCell(new ListCell<>() {
                @Override protected void updateItem(Food item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : VillageIcons.foodLabel(item));
                }
            });
            foodCombo.setOnAction(e -> quickFood = foodCombo.getValue());
            HBox.setHgrow(foodCombo, Priority.ALWAYS);
            foodCombo.setMaxWidth(Double.MAX_VALUE);

            int remaining = Math.max(0, res.getMaxFoodCapacity() - res.getTotalFoodCount());
            int qty = Math.min(10, remaining);
            Button deliverBtn = new Button("+" + qty);
            deliverBtn.getStyleClass().add("btn-gold");
            deliverBtn.setDisable(!canAct || qty <= 0);
            deliverBtn.setOnAction(e -> callbacks.onFeedReserve(res, foodCombo.getValue(), qty));
            restockRow.getChildren().addAll(foodCombo, deliverBtn);
            stockCard.getChildren().add(restockRow);

            contentBox.getChildren().add(stockCard);
        }

        // Occupants actuels
        if (b.getCapacity() > 0) {
            Label occTitle = new Label("OCCUPANTS ACTUELS (" + b.getOccupantsCount() + ")");
            occTitle.getStyleClass().add("label-section");
            contentBox.getChildren().add(occTitle);

            if (b.getOccupants().isEmpty()) {
                VBox emptyCard = new VBox(new Label("Aucun habitant à l'intérieur pour le moment."));
                emptyCard.getStyleClass().add("glass-card");
                contentBox.getChildren().add(emptyCard);
            } else {
                for (Character c : b.getOccupants()) {
                    contentBox.getChildren().add(createCharacterCard(c, canAct, true));
                }
            }
        }

        // Alertes de propreté sur l'ensemble du village
        List<Building> dirty = village.getBuildings().stream()
                .filter(Building::needsMaintenance)
                .sorted(Comparator.comparingInt(x -> x.getCleanliness().getScore()))
                .toList();
        if (!dirty.isEmpty()) {
            Label alertTitle = new Label("MAINTENANCE REQUISE (" + dirty.size() + ")");
            alertTitle.getStyleClass().add("label-section");
            contentBox.getChildren().add(alertTitle);
            for (Building db : dirty) {
                HBox row = new HBox(8);
                row.getStyleClass().addAll("glass-card", "glass-card-hover");
                row.setAlignment(Pos.CENTER_LEFT);
                Label n = new Label(db.getName());
                n.setStyle("-fx-font-size: 12px; -fx-font-weight: 600;");
                HBox.setHgrow(n, Priority.ALWAYS);
                Label badge = new Label(VillageIcons.cleanlinessLabel(db.getCleanliness()));
                badge.getStyleClass().addAll("badge-pill", cleanlinessStyle(db.getCleanliness()));
                row.getChildren().addAll(VillageIcons.createBuildingIcon(db, 24), n, badge);
                row.setOnMouseClicked(e -> callbacks.onSelectBuilding(db));
                contentBox.getChildren().add(row);
            }
        }
    }

    // =========================================================================
    // Onglet 1 : Habitants
    // =========================================================================

    private void buildCharactersTab() {
        boolean canAct = !village.isGameOver() && village.canSantaAct();

        FlowPane filters = new FlowPane(5, 5);
        for (CharacterFilter f : CharacterFilter.values()) {
            Button chip = new Button(f.label);
            chip.getStyleClass().add(f == activeFilter ? "filter-chip-active" : "filter-chip");
            chip.setOnAction(e -> {
                activeFilter = f;
                rebuildContent();
            });
            filters.getChildren().add(chip);
        }

        HBox sortRow = new HBox(8);
        sortRow.setAlignment(Pos.CENTER_LEFT);
        Label sortLbl = new Label("Trier :");
        sortLbl.getStyleClass().add("label-muted");
        ComboBox<CharacterSort> sortBox = new ComboBox<>();
        sortBox.getItems().addAll(CharacterSort.values());
        sortBox.setValue(activeSort);
        sortBox.setOnAction(e -> {
            activeSort = sortBox.getValue();
            rebuildContent();
        });

        List<Character> filtered = sortedAliveCharacters().stream()
                .filter(this::matchesFilter)
                .toList();

        Label countLbl = new Label(filtered.size() + " affichés");
        countLbl.getStyleClass().add("label-muted");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        sortRow.getChildren().addAll(sortLbl, sortBox, sp, countLbl);

        contentBox.getChildren().addAll(filters, sortRow);

        for (Character c : filtered) {
            contentBox.getChildren().add(createCharacterCard(c, canAct, false));
        }
    }

    private boolean matchesFilter(Character c) {
        return switch (activeFilter) {
            case ALL -> true;
            case ELVES -> c instanceof ChristmasElf || c instanceof PranksterElfDecorator || c instanceof ChristmasFairy;
            case VILLAGERS -> c instanceof ChildVisitor || c instanceof LivingSnowman || c instanceof NorthernSpirit;
            case REINDEER -> c instanceof Reindeer;
            case WOLVES -> c instanceof Lycanthrope;
            case OUTSIDE -> c.getOccupes() == null;
        };
    }

    private List<Character> sortedAliveCharacters() {
        return switch (activeSort) {
            case MAGIC_ASC -> village.getSortedAliveCharacters(CharacterSortCriteria.CHRISTMAS_MAGIC, true);
            case HUNGER_DESC -> village.getSortedAliveCharacters(CharacterSortCriteria.HUNGER, false);
            case FATIGUE_DESC -> village.getSortedAliveCharacters(CharacterSortCriteria.FATIGUE, false);
            case NAME_ASC -> village.getSortedAliveCharacters(CharacterSortCriteria.NAME, true);
        };
    }

    private VBox createCharacterCard(Character c, boolean canAct, boolean compact) {
        VBox card = new VBox(7);
        card.getStyleClass().add(c == selectedCharacter ? "selected-card" : "glass-card");

        HBox top = new HBox(9);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox info = new VBox(1);
        Label name = new Label(c.getName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        String loc = c.getOccupes() != null ? c.getOccupes().getName() : "Dehors (place du village)";
        Label sub = new Label(VillageIcons.characterRoleLabel(c) + (compact ? "" : " • " + loc));
        sub.getStyleClass().add("label-muted");
        sub.setStyle("-fx-font-size: 11px;");
        info.getChildren().addAll(name, sub);
        HBox.setHgrow(info, Priority.ALWAYS);

        top.getChildren().addAll(VillageIcons.createCharacterAvatar(c, 32), info);
        if (c.isResting()) {
            Label restBadge = new Label("Repos");
            restBadge.getStyleClass().addAll("badge-pill", "badge-cyan");
            top.getChildren().add(restBadge);
        }

        // 3 barres compactes
        VBox bars = new VBox(4);
        bars.getChildren().addAll(
                statRow("Magie", c.getChristmasMagic(), "stat-bar-magic"),
                statRow("Faim", c.getHunger(), "stat-bar-hunger"),
                statRow("Fatigue", c.getFatigue(), "stat-bar-fatigue")
        );

        HBox actions = new HBox(6);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Button boostBtn = new Button("+25 Magie");
        boostBtn.getStyleClass().add("btn-mini");
        boostBtn.setDisable(!canAct);
        boostBtn.setOnAction(e -> callbacks.onBoostCharacter(c));

        Button transferBtn = new Button("Transférer");
        transferBtn.getStyleClass().add("btn-mini");
        transferBtn.setDisable(!canAct);
        transferBtn.setOnAction(e -> callbacks.onTransferCharacter(c));
        actions.getChildren().addAll(boostBtn, transferBtn);

        card.getChildren().addAll(top, bars, actions);
        return card;
    }

    private HBox statRow(String label, int value, String barStyle) {
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        l.setPrefWidth(48);
        l.setStyle("-fx-font-size: 11px; -fx-text-fill: #9bb5d9;");
        ProgressBar pb = new ProgressBar(Math.clamp(value / 100.0, 0.0, 1.0));
        pb.getStyleClass().add(barStyle);
        HBox.setHgrow(pb, Priority.ALWAYS);
        pb.setMaxWidth(Double.MAX_VALUE);
        Label val = new Label(String.valueOf(value));
        val.getStyleClass().add("mono-text");
        val.setMinWidth(26);
        val.setAlignment(Pos.CENTER_RIGHT);
        val.setStyle("-fx-font-size: 11px; -fx-text-fill: #e2e8f0;");
        row.getChildren().addAll(l, pb, val);
        return row;
    }

    // =========================================================================
    // Onglet 2 : Colonie de Lycanthropes
    // =========================================================================

    private void buildColonyTab() {
        Colony colony = village.getLycanthropeColony();
        boolean canAct = !village.isGameOver() && village.canSantaAct();

        VBox banner = new VBox(8);
        banner.getStyleClass().add("lunar-banner");

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label colName = new Label(colony.getName());
        colName.getStyleClass().add("label-heading");
        HBox.setHgrow(colName, Priority.ALWAYS);
        Label stepPill = new Label("Étape " + colony.getStepCount());
        stepPill.getStyleClass().addAll("badge-pill", "badge-violet");
        topRow.getChildren().addAll(colName, stepPill);

        Label stats = new Label(colony.getPackCount() + " meute(s) • "
                + colony.getSolitaryLycanthropes().size() + " solitaire(s) • "
                + colony.getAllLycanthropes().size() + " loups actifs");
        stats.getStyleClass().add("label-muted");

        HBox seasonRow = new HBox(8);
        seasonRow.setAlignment(Pos.CENTER_LEFT);
        Label seasonBadge = new Label(colony.isMatingSeason()
                ? "PLEINE LUNE : SAISON DES AMOURS !"
                : "Lune calme (reproduction tous les 4 tours)");
        seasonBadge.getStyleClass().addAll("badge-pill", colony.isMatingSeason() ? "badge-gold" : "badge-violet");
        seasonRow.getChildren().add(seasonBadge);

        Button sootheBtn = new Button("Apaiser la meute aux sablés (1 action)");
        sootheBtn.getStyleClass().add("btn-violet");
        sootheBtn.setMaxWidth(Double.MAX_VALUE);
        sootheBtn.setGraphic(VillageIcons.createActionIcon(VillageIcons.ActionKind.SOOTHE, 14, Color.web("#ece5ff")));
        sootheBtn.setDisable(!canAct || colony.getAllLycanthropes().isEmpty());
        sootheBtn.setOnAction(e -> callbacks.onSootheWolves());

        banner.getChildren().addAll(topRow, stats, seasonRow, sootheBtn);
        contentBox.getChildren().add(banner);

        for (Pack pack : colony.getPacks()) {
            VBox packCard = new VBox(8);
            packCard.getStyleClass().add("glass-card");

            HBox pHead = new HBox(8);
            pHead.setAlignment(Pos.CENTER_LEFT);
            Label pName = new Label(pack.getName());
            pName.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #e9d5ff;");
            HBox.setHgrow(pName, Priority.ALWAYS);
            Label pCount = new Label(pack.getMembers().size() + " membres");
            pCount.getStyleClass().addAll("badge-pill", "badge-violet");
            pHead.getChildren().addAll(pName, pCount);

            String encName = pack.getEnclosure() != null ? pack.getEnclosure().getName() : "Aucun enclos assigné";
            Label encLbl = new Label("Enclos : " + encName);
            encLbl.getStyleClass().add("label-muted");
            packCard.getChildren().addAll(pHead, encLbl);

            AlphaCouple alpha = pack.getAlphaCouple();
            VBox alphaBox = new VBox(3);
            alphaBox.getStyleClass().add("alpha-card");
            Label aTitle = new Label("COUPLE ALPHA (α)");
            aTitle.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #ffd97d;");
            Label aText = new Label(alpha != null
                    ? alpha.getMale().getName() + "  &  " + alpha.getFemale().getName()
                    : "Aucun couple α constitué");
            aText.setStyle("-fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #fff6dc;");
            alphaBox.getChildren().addAll(aTitle, aText);
            packCard.getChildren().add(alphaBox);

            List<Lycanthrope> sortedMembers = pack.getMembers().stream()
                    .sorted(Comparator.comparingInt(l -> l.getRank() != null ? l.getRank().ordinal() : 99))
                    .toList();
            for (Lycanthrope wolf : sortedMembers) {
                packCard.getChildren().add(createWolfRow(wolf));
            }
            contentBox.getChildren().add(packCard);
        }

        List<Lycanthrope> solitaries = colony.getSolitaryLycanthropes();
        if (!solitaries.isEmpty()) {
            VBox solCard = new VBox(6);
            solCard.getStyleClass().add("glass-card");
            Label sTitle = new Label("LYCANTHROPES SOLITAIRES (" + solitaries.size() + ")");
            sTitle.getStyleClass().add("label-section");
            solCard.getChildren().add(sTitle);
            for (Lycanthrope wolf : solitaries) {
                solCard.getChildren().add(createWolfRow(wolf));
            }
            contentBox.getChildren().add(solCard);
        }
    }

    private HBox createWolfRow(Lycanthrope wolf) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 4 6 4 6; -fx-background-color: rgba(7, 15, 32, 0.55); -fx-background-radius: 8;");

        DominationRank rank = wolf.getRank();
        Label rankPill = new Label(rank != null ? rank.getSymbol() : "—");
        rankPill.getStyleClass().addAll("badge-pill", rank == DominationRank.ALPHA ? "badge-gold" : "badge-violet");
        rankPill.setMinWidth(28);
        rankPill.setAlignment(Pos.CENTER);

        VBox col = new VBox(1);
        Label name = new Label(wolf.getName());
        name.setStyle("-fx-font-size: 12px; -fx-font-weight: 600;");
        Label details = new Label(wolf.getAgeCategory().getLabel()
                + " • Force " + wolf.getStrength()
                + " • Niv " + wolf.getLevel()
                + " • Faim " + wolf.getHunger());
        details.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #9bb5d9;");
        col.getChildren().addAll(name, details);
        HBox.setHgrow(col, Priority.ALWAYS);

        Label magic = new Label("Magie " + wolf.getChristmasMagic());
        magic.getStyleClass().addAll("badge-pill", "badge-gold");
        magic.setStyle("-fx-font-size: 10.5px;");

        row.getChildren().addAll(rankPill, col, magic);
        return row;
    }

    // =========================================================================
    // Onglet 3 : Journal
    // =========================================================================

    private void buildJournalTab() {
        if (logHistory.isEmpty()) {
            VBox empty = new VBox(new Label("Le journal du Pôle Nord est encore vierge. Lancez des actions ou passez au tour suivant !"));
            empty.getStyleClass().add("glass-card");
            ((Label) empty.getChildren().getFirst()).setWrapText(true);
            contentBox.getChildren().add(empty);
            return;
        }

        for (TurnLogEntry entry : logHistory) {
            VBox card = new VBox(6);
            card.getStyleClass().add("glass-card");
            HBox head = new HBox(8);
            head.setAlignment(Pos.CENTER_LEFT);
            Label tLbl = new Label("Tour " + entry.tick());
            tLbl.getStyleClass().addAll("badge-pill", "badge-gold");
            Label hLbl = new Label(entry.time());
            hLbl.getStyleClass().add("mono-text");
            hLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #8faad0;");
            head.getChildren().addAll(tLbl, hLbl);
            card.getChildren().add(head);

            if (entry.events().isEmpty()) {
                Label quiet = new Label("Nuit paisible au Pôle Nord.");
                quiet.getStyleClass().add("label-muted");
                card.getChildren().add(quiet);
            } else {
                for (String ev : entry.events()) {
                    Label lbl = new Label(ev);
                    lbl.setWrapText(true);
                    lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + eventColor(ev) + ";");
                    card.getChildren().add(lbl);
                }
            }
            contentBox.getChildren().add(card);
        }
    }

    private String eventColor(String ev) {
        if (ev.contains("🚨") || ev.contains("⚠️") || ev.contains("💔") || ev.contains("😱") || ev.contains("🫠")) {
            return "#ff9ba5";
        }
        if (ev.contains("🧹") || ev.contains("🍪") || ev.contains("✨") || ev.contains("🛷")) {
            return "#a7f3d0";
        }
        if (ev.contains("🐺") || ev.contains("🌕") || ev.contains("🐾")) {
            return "#d8cbff";
        }
        if (ev.contains("🎤")) {
            return "#fde68a";
        }
        return "#dce9fb";
    }

    private String cleanlinessStyle(CleanlinessLevel level) {
        return switch (level) {
            case GOOD -> "badge-good";
            case FAIR -> "badge-fair";
            case POOR -> "badge-poor";
        };
    }
}
