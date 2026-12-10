package Village.JavaFx;

import Village.Building.Building;
import Village.Building.Type.Reserve;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.SantaVillage;
import Village.Simulation.SimulationState;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Dialogues modaux en verre dépoli, bannières toast animées et écran de fin de partie
 * intégrés directement dans la scène JavaFX.
 */
public final class VillageDialogs {

    /**
     * Catégories visuelles de notifications toast.
     */
    public enum ToastKind {
        /** Message informatif neutre. */
        INFO,
        /** Message confirmant le succès d'une action. */
        SUCCESS,
        /** Message signalant une erreur ou un refus. */
        ERROR
    }

    private VillageDialogs() {
    }

    /**
     * Affiche une bannière toast animée dans la couche dédiée.
     *
     * @param toastHost conteneur hôte du toast
     * @param message   texte à afficher
     * @param kind      catégorie visuelle du toast
     */
    public static void showToast(StackPane toastHost, String message, ToastKind kind) {
        if (toastHost == null || message == null || message.isBlank()) return;

        HBox banner = new HBox(10);
        banner.setAlignment(Pos.CENTER);
        banner.setMaxWidth(620);
        banner.setMaxHeight(Region.USE_PREF_SIZE);
        banner.getStyleClass().add("toast-banner");
        if (kind == ToastKind.ERROR) banner.getStyleClass().add("toast-error");
        if (kind == ToastKind.SUCCESS) banner.getStyleClass().add("toast-success");

        Label lbl = new Label(message);
        lbl.setWrapText(true);
        lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #f8fbff;");
        banner.getChildren().add(lbl);

        StackPane.setAlignment(banner, Pos.TOP_CENTER);
        toastHost.getChildren().setAll(banner);
        toastHost.setVisible(true);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(180), banner);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        PauseTransition hold = new PauseTransition(Duration.seconds(3.2));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(320), banner);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        SequentialTransition seq = new SequentialTransition(fadeIn, hold, fadeOut);
        seq.setOnFinished(e -> {
            toastHost.getChildren().remove(banner);
            if (toastHost.getChildren().isEmpty()) {
                toastHost.setVisible(false);
            }
        });
        seq.play();
    }

    /**
     * Ouvre un dialogue modal permettant de choisir un aliment et une quantité à livrer
     * dans la réserve spécifiée.
     *
     * @param modalLayer couche modale de la scène
     * @param reserve    réserve alimentaire ciblée
     * @param onConfirm  callback exécuté lors de la validation avec l'aliment et la quantité choisis
     */
    public static void showFeedDialog(
            StackPane modalLayer,
            Reserve reserve,
            BiConsumer<Food, Integer> onConfirm) {
        if (reserve == null) return;
        int remaining = Math.max(0, reserve.getMaxFoodCapacity() - reserve.getTotalFoodCount());

        VBox card = new VBox(14);
        card.getStyleClass().add("dialog-card");
        card.setMaxWidth(420);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        Label title = new Label("Ravitailler la Réserve");
        title.getStyleClass().add("title-serif");
        title.setStyle("-fx-font-size: 19px;");

        Label sub = new Label(reserve.getName() + " • Espace disponible : " + remaining + " rations");
        sub.getStyleClass().add("label-muted");

        ComboBox<Food> foodCombo = new ComboBox<>();
        foodCombo.getItems().addAll(Food.values());
        foodCombo.setValue(Food.OATMEAL);
        foodCombo.setMaxWidth(Double.MAX_VALUE);
        foodCombo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Food item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(VillageIcons.foodLabel(item) + " (faim -" + item.getFoodValue() + ", stock: " + reserve.getFoodQuantity(item) + ")");
            }
        });
        foodCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Food item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : VillageIcons.foodLabel(item) + " (stock: " + reserve.getFoodQuantity(item) + ")");
            }
        });

        ComboBox<Integer> qtyCombo = new ComboBox<>();
        for (int q : List.of(5, 10, 15, 20)) {
            if (q <= remaining) qtyCombo.getItems().add(q);
        }
        if (qtyCombo.getItems().isEmpty() && remaining > 0) {
            qtyCombo.getItems().add(remaining);
        }
        if (!qtyCombo.getItems().isEmpty()) {
            qtyCombo.setValue(qtyCombo.getItems().contains(10) ? 10 : qtyCombo.getItems().getFirst());
        }
        qtyCombo.setMaxWidth(Double.MAX_VALUE);

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        Button cancelBtn = new Button("Annuler");
        cancelBtn.getStyleClass().add("btn-ghost");
        cancelBtn.setOnAction(e -> closeModal(modalLayer));

        Button confirmBtn = new Button("Livrer (1 action)");
        confirmBtn.getStyleClass().add("btn-gold");
        confirmBtn.setDisable(remaining <= 0 || qtyCombo.getValue() == null);
        confirmBtn.setOnAction(e -> {
            Food f = foodCombo.getValue();
            Integer q = qtyCombo.getValue();
            closeModal(modalLayer);
            if (f != null && q != null) onConfirm.accept(f, q);
        });
        buttons.getChildren().addAll(cancelBtn, confirmBtn);

        card.getChildren().addAll(title, sub, new Label("Aliment :"), foodCombo, new Label("Quantité :"), qtyCombo, buttons);
        openModal(modalLayer, card);
    }

    /**
     * Ouvre un dialogue modal permettant de transférer un personnage vivant vers un bâtiment compatible.
     *
     * @param modalLayer  couche modale de la scène
     * @param village     modèle du village
     * @param preselected personnage présélectionné (peut être {@code null})
     * @param onConfirm   callback exécuté lors de la validation avec le personnage et le bâtiment cible
     */
    public static void showTransferDialog(
            StackPane modalLayer,
            SantaVillage village,
            Character preselected,
            BiConsumer<Character, Building> onConfirm) {
        List<Character> alive = village.getCharacters().stream().filter(Character::isAlive).toList();
        if (alive.isEmpty()) return;

        VBox card = new VBox(14);
        card.getStyleClass().add("dialog-card");
        card.setMaxWidth(450);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        Label title = new Label("Escorter un habitant");
        title.getStyleClass().add("title-serif");
        title.setStyle("-fx-font-size: 19px;");

        ComboBox<Character> charCombo = new ComboBox<>();
        charCombo.getItems().addAll(alive);
        charCombo.setValue(preselected != null && preselected.isAlive() ? preselected : alive.getFirst());
        charCombo.setMaxWidth(Double.MAX_VALUE);
        charCombo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Character item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + VillageIcons.characterRoleLabel(item) + ")");
            }
        });
        charCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Character item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + VillageIcons.characterRoleLabel(item) + ")");
            }
        });

        ComboBox<Building> destCombo = new ComboBox<>();
        destCombo.setMaxWidth(Double.MAX_VALUE);
        destCombo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Building item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getOccupantsCount() + "/" + item.getCapacity() + ")");
            }
        });
        destCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Building item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getOccupantsCount() + "/" + item.getCapacity() + ")");
            }
        });

        Button confirmBtn = new Button("Transférer (1 action)");
        confirmBtn.getStyleClass().add("btn-action");

        Runnable refreshDestinations = () -> {
            Character c = charCombo.getValue();
            destCombo.getItems().clear();
            if (c != null) {
                List<Building> valid = village.getBuildings().stream()
                        .filter(b -> b.isOpen() && b != c.getOccupes()
                                && b.getOccupantsCount() < b.getCapacity()
                                && b.canAdmit(c))
                        .toList();
                destCombo.getItems().addAll(valid);
                if (!valid.isEmpty()) destCombo.setValue(valid.getFirst());
            }
            confirmBtn.setDisable(destCombo.getValue() == null);
        };
        charCombo.setOnAction(e -> refreshDestinations.run());
        destCombo.setOnAction(e -> confirmBtn.setDisable(destCombo.getValue() == null));
        refreshDestinations.run();

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        Button cancelBtn = new Button("Annuler");
        cancelBtn.getStyleClass().add("btn-ghost");
        cancelBtn.setOnAction(e -> closeModal(modalLayer));

        confirmBtn.setOnAction(e -> {
            Character c = charCombo.getValue();
            Building b = destCombo.getValue();
            closeModal(modalLayer);
            if (c != null && b != null) onConfirm.accept(c, b);
        });
        buttons.getChildren().addAll(cancelBtn, confirmBtn);

        card.getChildren().addAll(title, new Label("Habitant :"), charCombo, new Label("Destination compatible :"), destCombo, buttons);
        openModal(modalLayer, card);
    }

    /**
     * Affiche l'écran modal de fin de partie (victoire ou défaite) avec le bilan
     * et l'option de relancer une partie.
     *
     * @param modalLayer couche modale de la scène
     * @param village    modèle du village terminé
     * @param onReplay   action exécutée si l'utilisateur clique sur « Rejouer une partie »
     */
    public static void showGameOverOverlay(
            StackPane modalLayer,
            SantaVillage village,
            Runnable onReplay) {
        boolean victory = village.getState() == SimulationState.VICTORY;

        VBox card = new VBox(14);
        card.getStyleClass().add(victory ? "overlay-card-victory" : "overlay-card-defeat");
        card.setMaxWidth(520);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setAlignment(Pos.CENTER);

        Label title = new Label(victory
                ? "VICTOIRE ! La tournée du Père Noël décolle !"
                : "DÉFAITE... La magie de Noël s'est éteinte");
        title.getStyleClass().add("title-serif");
        title.setStyle("-fx-font-size: 22px; -fx-text-fill: " + (victory ? "#ffd97d;" : "#ff9ba5;"));
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);

        Label story = new Label(victory
                ? "Les rennes ont mis le turbo, les lutins applaudissent et même les loups-garous hurlent « Vive Noël ! » au clair de lune !"
                : "Noël est reporté au 25 juillet. Les lutins ont réservé des billets pour Hawaï et le traîneau est en panne sèche de paillettes !");
        story.setWrapText(true);
        story.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #e2e8f0; -fx-text-alignment: center;");

        HBox stats = new HBox(14);
        stats.setAlignment(Pos.CENTER);
        Label s1 = new Label("Magie : " + village.getTotalMagic());
        s1.getStyleClass().addAll("badge-pill", victory ? "badge-gold" : "badge-poor");
        Label s2 = new Label("Tours : " + village.getTickCount());
        s2.getStyleClass().addAll("badge-pill", "badge-cyan");
        Label s3 = new Label("Horloge : " + village.getVillageTime());
        s3.getStyleClass().addAll("badge-pill", "badge-violet");
        stats.getChildren().addAll(s1, s2, s3);

        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER);
        Button replayBtn = new Button("Rejouer une partie");
        replayBtn.getStyleClass().add("btn-primary");
        replayBtn.setOnAction(e -> {
            closeModal(modalLayer);
            if (onReplay != null) onReplay.run();
        });

        Button inspectBtn = new Button("Observer le village");
        inspectBtn.getStyleClass().add("btn-ghost");
        inspectBtn.setOnAction(e -> closeModal(modalLayer));
        buttons.getChildren().addAll(inspectBtn, replayBtn);

        card.getChildren().addAll(title, story, stats, buttons);
        openModal(modalLayer, card);
    }

    private static void openModal(StackPane modalLayer, Region card) {
        modalLayer.getChildren().setAll(card);
        modalLayer.setVisible(true);
        modalLayer.setMouseTransparent(false);
    }

    private static void closeModal(StackPane modalLayer) {
        modalLayer.getChildren().clear();
        modalLayer.setVisible(false);
        modalLayer.setMouseTransparent(true);
    }
}
