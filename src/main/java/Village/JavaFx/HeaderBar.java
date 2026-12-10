package Village.JavaFx;

import Village.SantaVillage;
import Village.Simulation.SimulationState;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.time.LocalTime;

/**
 * Barre supérieure en verre dépoli affichant le titre, le tour, l'horloge de la Tour,
 * la jauge de magie de Noël, les orbes d'actions du Père Noël et les contrôles globaux.
 */
public final class HeaderBar extends HBox {

    private final Label tickBadge = new Label("Tour 0");
    private final Label stateBadge = new Label("En cours");
    private final Canvas analogClock = new Canvas(34, 34);
    private final Label timeLabel = new Label("18:00:00");
    private final Canvas magicGauge = new Canvas(290, 32);
    private final Label magicDeltaLabel = new Label("");
    private final Circle[] actionOrbs = new Circle[3];
    private final Label actionsLabel = new Label("3/3");
    private final ToggleButton autoAiButton = new ToggleButton("Auto IA");
    private final Button resetButton = new Button("Rejouer");

    private int previousMagic = -1;

    /**
     * Construit la barre d'en-tête avec l'horloge, la jauge de magie, les orbes d'actions
     * et les boutons de contrôle globaux.
     *
     * @param onToggleAutoAi callback déclenché lors de l'activation/désactivation de l'IA
     * @param onResetGame    callback déclenché lors du redémarrage de la partie
     */
    public HeaderBar(Runnable onToggleAutoAi, Runnable onResetGame) {
        getStyleClass().add("header-bar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(16);

        // 1. Titre + Badges
        HBox brandBox = new HBox(10);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        VBox titleCol = new VBox(3);
        Label title = new Label("Le Village du Père Noël");
        title.getStyleClass().add("title-serif");
        title.setStyle("-fx-font-size: 18px;");

        HBox subBadges = new HBox(6);
        subBadges.setAlignment(Pos.CENTER_LEFT);
        tickBadge.getStyleClass().addAll("badge-pill", "badge-cyan");
        stateBadge.getStyleClass().addAll("badge-pill", "badge-good");
        subBadges.getChildren().addAll(tickBadge, stateBadge);
        titleCol.getChildren().addAll(title, subBadges);
        brandBox.getChildren().addAll(VillageIcons.createHeaderEmblem(38), titleCol);

        // 2. Tour de l'Horloge
        HBox clockBox = new HBox(8);
        clockBox.setAlignment(Pos.CENTER_LEFT);
        clockBox.setStyle("-fx-background-color: rgba(7, 15, 32, 0.72); -fx-background-radius: 10; "
                + "-fx-border-color: rgba(246, 200, 106, 0.30); -fx-border-radius: 10; -fx-padding: 5 11 5 9;");
        VBox clockText = new VBox(1);
        Label clockTitle = new Label("HORLOGE");
        clockTitle.setStyle("-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-text-fill: #8faad0;");
        timeLabel.getStyleClass().add("mono-text");
        timeLabel.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #ffe8a8;");
        clockText.getChildren().addAll(clockTitle, timeLabel);
        clockBox.getChildren().addAll(analogClock, clockText);

        // 3. Jauge de Magie
        VBox magicBox = new VBox(2);
        magicBox.setAlignment(Pos.CENTER_LEFT);
        HBox magicHeader = new HBox(8);
        magicHeader.setAlignment(Pos.CENTER_LEFT);
        Label magicTitle = new Label("MAGIE DE NOËL");
        magicTitle.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #ffd97d;");
        magicDeltaLabel.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold;");
        magicHeader.getChildren().addAll(magicTitle, magicDeltaLabel);
        magicBox.getChildren().addAll(magicHeader, magicGauge);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // 4. Orbes d'actions du Père Noël + Contrôles
        HBox actionsBox = new HBox(8);
        actionsBox.setAlignment(Pos.CENTER);
        actionsBox.setStyle("-fx-background-color: rgba(7, 15, 32, 0.72); -fx-background-radius: 10; "
                + "-fx-border-color: rgba(165, 212, 255, 0.22); -fx-border-radius: 10; -fx-padding: 6 12 6 12;");
        Label actTitle = new Label("Actions");
        actTitle.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #b9d1ef;");
        HBox orbsRow = new HBox(5);
        orbsRow.setAlignment(Pos.CENTER);
        for (int i = 0; i < 3; i++) {
            Circle orb = new Circle(6.5);
            actionOrbs[i] = orb;
            orbsRow.getChildren().add(orb);
        }
        actionsLabel.getStyleClass().add("mono-text");
        actionsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #ffd97d;");
        actionsBox.getChildren().addAll(actTitle, orbsRow, actionsLabel);

        autoAiButton.getStyleClass().add("btn-ghost");
        autoAiButton.setGraphic(VillageIcons.createActionIcon(VillageIcons.ActionKind.AUTO_AI, 13, Color.web("#6ff0bc")));
        autoAiButton.setTooltip(new Tooltip("Activer/désactiver le Père Noël automatique"));
        autoAiButton.setOnAction(e -> {
            updateAutoAiStyle();
            if (onToggleAutoAi != null) onToggleAutoAi.run();
        });

        resetButton.getStyleClass().add("btn-ghost");
        resetButton.setGraphic(VillageIcons.createActionIcon(VillageIcons.ActionKind.RESET, 13, Color.web("#ffd97d")));
        resetButton.setTooltip(new Tooltip("Démarrer une nouvelle partie (R)"));
        resetButton.setOnAction(e -> {
            if (onResetGame != null) onResetGame.run();
        });

        HBox controls = new HBox(8, actionsBox, autoAiButton, resetButton);
        controls.setAlignment(Pos.CENTER_RIGHT);
        HBox.setMargin(controls, new Insets(0));

        getChildren().addAll(brandBox, clockBox, magicBox, spacer, controls);
    }

    /**
     * Met à jour l'état visuel du bouton Auto IA.
     *
     * @param selected {@code true} si le mode automatique est actif
     */
    public void setAutoAiSelected(boolean selected) {
        autoAiButton.setSelected(selected);
        updateAutoAiStyle();
    }

    private void updateAutoAiStyle() {
        if (autoAiButton.isSelected()) {
            autoAiButton.getStyleClass().removeAll("btn-ghost");
            if (!autoAiButton.getStyleClass().contains("btn-emerald")) {
                autoAiButton.getStyleClass().add("btn-emerald");
            }
            autoAiButton.setText("Auto IA : ON");
        } else {
            autoAiButton.getStyleClass().removeAll("btn-emerald");
            if (!autoAiButton.getStyleClass().contains("btn-ghost")) {
                autoAiButton.getStyleClass().add("btn-ghost");
            }
            autoAiButton.setText("Auto IA");
        }
    }

    /**
     * Rafraîchit tous les indicateurs de la barre d'en-tête à partir du modèle du village.
     *
     * @param village le modèle du village
     */
    public void render(SantaVillage village) {
        if (village == null) return;

        tickBadge.setText("Tour " + village.getTickCount());

        SimulationState state = village.getState();
        stateBadge.getStyleClass().removeAll("badge-good", "badge-gold", "badge-poor");
        switch (state) {
            case RUNNING -> {
                stateBadge.setText("En cours");
                stateBadge.getStyleClass().add("badge-good");
            }
            case VICTORY -> {
                stateBadge.setText("Victoire !");
                stateBadge.getStyleClass().add("badge-gold");
            }
            case DEFEAT -> {
                stateBadge.setText("Défaite");
                stateBadge.getStyleClass().add("badge-poor");
            }
        }

        String timeStr = village.getVillageTime();
        timeLabel.setText(timeStr);
        drawAnalogClock(timeStr);

        int current = village.getTotalMagic();
        int victory = village.getVictoryMagicThreshold();
        int defeat = village.getDefeatMagicThreshold();

        if (previousMagic >= 0 && current != previousMagic) {
            int delta = current - previousMagic;
            magicDeltaLabel.setText((delta > 0 ? "+" : "") + delta);
            magicDeltaLabel.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: "
                    + (delta >= 0 ? "#6ff0bc;" : "#ff9ba5;"));
        } else if (previousMagic < 0) {
            magicDeltaLabel.setText("");
        }
        previousMagic = current;

        drawMagicGauge(current, victory, defeat);

        int left = village.getSantaActionsLeft();
        actionsLabel.setText(left + "/3");
        for (int i = 0; i < 3; i++) {
            if (i < left) {
                actionOrbs[i].setFill(Color.web("#ffd97d"));
                actionOrbs[i].setStroke(Color.web("#fff3c4"));
                actionOrbs[i].setOpacity(1.0);
            } else {
                actionOrbs[i].setFill(Color.web("#1e293b"));
                actionOrbs[i].setStroke(Color.web("#475569"));
                actionOrbs[i].setOpacity(0.55);
            }
        }
    }

    /**
     * Réinitialise l'historique utilisé pour afficher le delta de magie entre deux tours.
     */
    public void resetDeltaHistory() {
        previousMagic = -1;
        magicDeltaLabel.setText("");
    }

    private void drawAnalogClock(String timeStr) {
        GraphicsContext g = analogClock.getGraphicsContext2D();
        double w = analogClock.getWidth();
        double h = analogClock.getHeight();
        double cx = w / 2.0;
        double cy = h / 2.0;
        double r = w * 0.44;
        g.clearRect(0, 0, w, h);

        g.setFill(Color.web("#fff7e0"));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setStroke(Color.web("#f6c86a"));
        g.setLineWidth(2.0);
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);

        int hour = 18;
        int min = 0;
        try {
            LocalTime lt = LocalTime.parse(timeStr);
            hour = lt.getHour() % 12;
            min = lt.getMinute();
        } catch (Exception ignored) {
        }

        double hAngle = Math.toRadians((hour + min / 60.0) * 30.0 - 90.0);
        double mAngle = Math.toRadians(min * 6.0 - 90.0);
        g.setStroke(Color.web("#0f172a"));
        g.setLineWidth(2.0);
        g.strokeLine(cx, cy, cx + Math.cos(hAngle) * r * 0.52, cy + Math.sin(hAngle) * r * 0.52);
        g.setLineWidth(1.4);
        g.strokeLine(cx, cy, cx + Math.cos(mAngle) * r * 0.78, cy + Math.sin(mAngle) * r * 0.78);
        g.setFill(Color.web("#b51f31"));
        g.fillOval(cx - 2, cy - 2, 4, 4);
    }

    private void drawMagicGauge(int current, int victory, int defeat) {
        GraphicsContext g = magicGauge.getGraphicsContext2D();
        double w = magicGauge.getWidth();
        double h = magicGauge.getHeight();
        g.clearRect(0, 0, w, h);

        double barY = 4;
        double barH = 18;
        g.setFill(Color.web("#070f20"));
        g.fillRoundRect(0, barY, w, barH, 9, 9);
        g.setStroke(Color.color(0.65, 0.83, 1.0, 0.25));
        g.setLineWidth(1.1);
        g.strokeRoundRect(0, barY, w, barH, 9, 9);

        double ratio = Math.clamp((double) current / Math.max(1, victory), 0.0, 1.0);
        double fillW = Math.max(8, (w - 2) * ratio);
        LinearGradient fillGrad = (current <= defeat + 40)
                ? new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ef4759")), new Stop(1, Color.web("#f59e0b")))
                : new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f59e0b")), new Stop(0.6, Color.web("#ffd97d")), new Stop(1, Color.web("#3ed89a")));
        g.setFill(fillGrad);
        g.fillRoundRect(1, barY + 1, Math.min(w - 2, fillW), barH - 2, 8, 8);

        // Repère seuil de défaite
        double defeatX = w * Math.clamp((double) defeat / Math.max(1, victory), 0.0, 1.0);
        g.setStroke(Color.web("#ff7584"));
        g.setLineWidth(1.8);
        g.strokeLine(defeatX, barY - 2, defeatX, barY + barH + 2);

        g.setFont(Font.font("JetBrainsMono Nerd Font", FontWeight.BOLD, 11));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        String label = current + " / " + victory + "  (min " + defeat + ")";
        g.setFill(Color.color(0.02, 0.05, 0.12, 0.85));
        g.fillText(label, w / 2.0 + 1, barY + barH / 2.0 + 1);
        g.setFill(Color.WHITE);
        g.fillText(label, w / 2.0, barY + barH / 2.0);
    }
}
