package Village.fx;

import Village.JavaFXView;
import Village.SantaVillage;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Objects;

/**
 * Application JavaFX principale du Village de Noël.
 * <p>
 * Configure la fenêtre, applique le thème CSS "Nuit Polaire Enchantée",
 * raccorde les raccourcis clavier et gère le mode capture visuelle
 * ({@code -Dvillage.snapshot=<chemin.png>}).
 * </p>
 */
public class VillageFXApp extends Application {

    private JavaFXView fxView;

    /**
     * Construit l'application JavaFX du Village de Noël.
     */
    public VillageFXApp() {
    }

    @Override
    public void start(Stage stage) {
        SantaVillage village = SantaVillage.createDefaultVillage();
        fxView = new JavaFXView();
        Parent root = fxView.createRoot(village);

        Scene scene = new Scene(root, 1380, 860);
        String cssUrl = Objects.requireNonNull(
                getClass().getResource("/village/village-theme.css"),
                "village-theme.css introuvable"
        ).toExternalForm();
        scene.getStylesheets().add(cssUrl);

        scene.setOnKeyPressed(e -> {
            if (fxView.isModalOpen()) {
                return;
            }
            if (e.getCode() == KeyCode.SPACE) {
                fxView.performNextTick();
                e.consume();
            } else if (e.getCode() == KeyCode.J) {
                fxView.performJoke();
                e.consume();
            } else if (e.getCode() == KeyCode.R) {
                fxView.resetGame();
                e.consume();
            } else if (e.getCode() == KeyCode.DIGIT1) {
                fxView.selectInspectorTab(0);
            } else if (e.getCode() == KeyCode.DIGIT2) {
                fxView.selectInspectorTab(1);
            } else if (e.getCode() == KeyCode.DIGIT3) {
                fxView.selectInspectorTab(2);
            } else if (e.getCode() == KeyCode.DIGIT4) {
                fxView.selectInspectorTab(3);
            }
        });

        stage.setTitle("Le Village du Père Noël — Simulation Enchantée");
        stage.getIcons().add(VillageIcons.createWindowIcon());
        stage.setMinWidth(1120);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> fxView.shutdown());
        stage.show();

        String snapshotPath = System.getProperty("village.snapshot");
        if (snapshotPath != null && !snapshotPath.isBlank()) {
            scheduleSnapshotAndExit(scene, snapshotPath);
        }
    }

    private void scheduleSnapshotAndExit(Scene scene, String snapshotPath) {
        int ticks = Integer.getInteger("village.snapshot.ticks", 0);
        int tab = Integer.getInteger("village.snapshot.tab", 0);
        for (int i = 0; i < ticks; i++) {
            fxView.performNextTick();
        }
        fxView.selectInspectorTab(tab);

        PauseTransition wait = new PauseTransition(Duration.millis(450));
        wait.setOnFinished(e -> {
            fxView.renderMapNow();
            WritableImage img = scene.snapshot(null);
            savePng(img, new File(snapshotPath));
            fxView.shutdown();
            Platform.exit();
        });
        wait.play();
    }

    private static void savePng(WritableImage fxImage, File target) {
        try {
            int w = (int) fxImage.getWidth();
            int h = (int) fxImage.getHeight();
            BufferedImage bImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            PixelReader reader = fxImage.getPixelReader();
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    bImg.setRGB(x, y, reader.getArgb(x, y));
                }
            }
            if (target.getParentFile() != null) {
                target.getParentFile().mkdirs();
            }
            ImageIO.write(bImg, "png", target);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void stop() {
        if (fxView != null) {
            fxView.shutdown();
        }
    }

    /**
     * Point d'entrée autonome pour lancer directement l'application JavaFX.
     *
     * @param args arguments de ligne de commande
     */
    public static void main(String[] args) {
        launch(args);
    }
}
