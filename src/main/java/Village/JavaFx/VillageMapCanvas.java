package Village.JavaFx;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.*;
import Village.Character.Character;
import Village.Character.Types.LivingSnowman;
import Village.Character.Types.Lycanthrope;
import Village.Character.Types.Reindeer;
import Village.SantaVillage;
import Village.Simulation.SimulationState;
import javafx.animation.AnimationTimer;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.*;
import java.util.function.Consumer;

/**
 * Carte interactive animée du Village de Noël ("Nuit Polaire Enchantée").
 * <p>
 * Affiche le ciel boréal, les montagnes enneigées, les chemins, les sapins,
 * les 13 bâtiments illustrés vectoriellement, les occupants, la neige tombante,
 * le traîneau du Père Noël et les effets de particules des actions.
 * </p>
 */
public final class VillageMapCanvas extends Pane {

    /**
     * Types d'effets de particules déclenchés lors des actions du Père Noël.
     */
    public enum EffectKind {
        /** Particules bleutées de nettoyage. */
        CLEAN,
        /** Étoiles dorées de boost magique. */
        BOOST,
        /** Particules orangées de ravitaillement. */
        FEED,
        /** Particules violettes d'apaisement des loups. */
        SOOTHE,
        /** Étoiles roses de blague de Noël. */
        JOKE,
        /** Étoiles dorées d'escorte / transfert. */
        TRANSFER
    }

    private record Snowflake(double x, double y, double speed, double radius, double phase, double alpha) {
    }

    private record Star(double xNorm, double yNorm, double radius, double phase) {
    }

    private static class Particle {
        double x, y, vx, vy, life, maxLife, size;
        Color color;
        boolean star;
    }

    private static class BuildingSlot {
        final Building building;
        double cx, cy, w, h;

        BuildingSlot(Building building) {
            this.building = building;
        }

        boolean contains(double px, double py) {
            return px >= cx - w / 2.0 - 8 && px <= cx + w / 2.0 + 8
                    && py >= cy - h / 2.0 - 14 && py <= cy + h / 2.0 + 26;
        }
    }

    private final Canvas canvas = new Canvas();
    private final List<Snowflake> snowflakes = new ArrayList<>();
    private final List<Star> stars = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();
    private final List<BuildingSlot> slots = new ArrayList<>();
    private final Random random = new Random(42);
    private final Tooltip hoverTooltip = new Tooltip();

    private SantaVillage village;
    private Building selectedBuilding;
    private Building hoveredBuilding;
    private Consumer<Building> onBuildingSelected;
    private AnimationTimer timer;
    private long lastNanos = 0;
    private double animTime = 0;
    private double sleighX = -0.25;
    private double sleighCooldown = 4.0;

    /**
     * Construit le canevas interactif de la carte du village et démarre son animation.
     */
    public VillageMapCanvas() {
        getStyleClass().add("map-container");
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());

        initAtmosphere();
        setupMouseHandlers();
        startAnimation();
    }

    private void initAtmosphere() {
        for (int i = 0; i < 85; i++) {
            stars.add(new Star(
                    random.nextDouble(),
                    0.02 + random.nextDouble() * 0.25,
                    0.8 + random.nextDouble() * 1.9,
                    random.nextDouble() * Math.PI * 2
            ));
        }
        for (int i = 0; i < 95; i++) {
            snowflakes.add(new Snowflake(
                    random.nextDouble() * 1200,
                    random.nextDouble() * 800,
                    18 + random.nextDouble() * 34,
                    1.2 + random.nextDouble() * 2.4,
                    random.nextDouble() * Math.PI * 2,
                    0.35 + random.nextDouble() * 0.55
            ));
        }
        hoverTooltip.setShowDelay(javafx.util.Duration.millis(250));
    }

    private void setupMouseHandlers() {
        canvas.setOnMouseMoved(e -> {
            Building hit = findBuildingAt(e.getX(), e.getY());
            if (hit != hoveredBuilding) {
                hoveredBuilding = hit;
                canvas.setCursor(hit != null ? Cursor.HAND : Cursor.DEFAULT);
                if (hit != null) {
                    String extra = (hit instanceof Reserve r)
                            ? "Stock : " + r.getTotalFoodCount() + "/" + r.getMaxFoodCapacity()
                            : "Occupants : " + hit.getOccupantsCount() + "/" + hit.getCapacity();
                    hoverTooltip.setText(hit.getName() + "\n"
                            + VillageIcons.buildingCategoryLabel(hit) + " • "
                            + VillageIcons.cleanlinessLabel(hit.getCleanliness()) + "\n" + extra);
                    Tooltip.install(canvas, hoverTooltip);
                } else {
                    Tooltip.uninstall(canvas, hoverTooltip);
                }
            }
        });

        canvas.setOnMouseExited(e -> {
            hoveredBuilding = null;
            canvas.setCursor(Cursor.DEFAULT);
        });

        canvas.setOnMouseClicked(e -> {
            Building hit = findBuildingAt(e.getX(), e.getY());
            if (hit != null) {
                selectedBuilding = hit;
                if (onBuildingSelected != null) {
                    onBuildingSelected.accept(hit);
                }
            }
        });
    }

    private Building findBuildingAt(double x, double y) {
        for (int i = slots.size() - 1; i >= 0; i--) {
            BuildingSlot slot = slots.get(i);
            if (slot.contains(x, y)) {
                return slot.building;
            }
        }
        return null;
    }

    private void startAnimation() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0) {
                    lastNanos = now;
                }
                double dt = Math.min(0.05, (now - lastNanos) / 1_000_000_000.0);
                lastNanos = now;
                updateAndRender(dt);
            }
        };
        timer.start();
    }

    /**
     * Arrête la boucle d'animation JavaFX de la carte.
     */
    public void stopAnimation() {
        if (timer != null) {
            timer.stop();
        }
    }

    /**
     * Définit le callback appelé lorsqu'un bâtiment est cliqué sur la carte.
     *
     * @param onBuildingSelected callback recevant le bâtiment sélectionné
     */
    public void setOnBuildingSelected(Consumer<Building> onBuildingSelected) {
        this.onBuildingSelected = onBuildingSelected;
    }

    /**
     * Met en surbrillance le bâtiment sélectionné sur la carte.
     *
     * @param selectedBuilding bâtiment sélectionné (ou {@code null})
     */
    public void setSelectedBuilding(Building selectedBuilding) {
        this.selectedBuilding = selectedBuilding;
    }

    /**
     * Attache le modèle du village à la carte et recalcule les emplacements des bâtiments.
     *
     * @param village le modèle du village à afficher
     */
    public void updateVillage(SantaVillage village) {
        this.village = village;
        rebuildSlots();
    }

    /**
     * Force un rendu immédiat (utile pour les captures d'écran ou tests visuels).
     */
    public void renderNow() {
        updateAndRender(0.016);
    }

    /**
     * Génère une gerbe de particules animées au-dessus du bâtiment ciblé.
     *
     * @param target bâtiment cible (ou {@code null} pour le centre de la carte)
     * @param kind   type d'effet visuel à déclencher
     */
    public void spawnEffect(Building target, EffectKind kind) {
        double tx = getWidth() * 0.5;
        double ty = getHeight() * 0.5;
        if (target != null) {
            for (BuildingSlot slot : slots) {
                if (slot.building == target) {
                    tx = slot.cx;
                    ty = slot.cy;
                    break;
                }
            }
        }
        Color primary = switch (kind) {
            case CLEAN -> Color.web("#7fd8ff");
            case BOOST, TRANSFER -> Color.web("#ffd97d");
            case FEED -> Color.web("#fb923c");
            case SOOTHE -> Color.web("#c4b5fd");
            case JOKE -> Color.web("#f472b6");
        };
        int count = (kind == EffectKind.JOKE) ? 28 : 18;
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 24 + random.nextDouble() * 68;
            p.x = tx + (random.nextDouble() - 0.5) * 26;
            p.y = ty + (random.nextDouble() - 0.5) * 20;
            p.vx = Math.cos(angle) * speed;
            p.vy = Math.sin(angle) * speed - 24;
            p.maxLife = 0.7 + random.nextDouble() * 0.65;
            p.life = p.maxLife;
            p.size = 2.5 + random.nextDouble() * 4.0;
            p.color = (i % 3 == 0) ? Color.WHITE : primary;
            p.star = (kind == EffectKind.BOOST || kind == EffectKind.JOKE || i % 2 == 0);
            particles.add(p);
        }
    }

    private void rebuildSlots() {
        slots.clear();
        if (village == null) {
            return;
        }
        for (Building b : village.getBuildings()) {
            slots.add(new BuildingSlot(b));
        }
        if (getWidth() > 10 && getHeight() > 10) {
            layoutBuildings(getWidth(), getHeight());
        }
    }

    private void updateAndRender(double dt) {
        double w = getWidth();
        double h = getHeight();
        if (w <= 10 || h <= 10) {
            return;
        }
        animTime += dt;
        updateParticles(dt, w, h);
        updateSleigh(dt);

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        drawSkyAndAurora(g, w, h);
        drawMoon(g, w, h);
        drawSleigh(g, w, h);
        drawMountainsAndGround(g, w, h);
        layoutBuildings(w, h);
        drawPathsAndCentralTree(g, w, h);
        drawBuildings(g, w, h);
        drawOutdoorCharacters(g, w, h);
        drawSnow(g, w, h);
        drawEffectParticles(g);
    }

    private void updateParticles(double dt, double w, double h) {
        for (int i = 0; i < snowflakes.size(); i++) {
            Snowflake s = snowflakes.get(i);
            double nx = s.x + Math.sin(animTime * 0.9 + s.phase) * 14 * dt;
            double ny = s.y + s.speed * dt;
            if (ny > h + 8) {
                ny = -8;
                nx = random.nextDouble() * w;
            }
            if (nx < -10) nx = w + 5;
            if (nx > w + 10) nx = -5;
            snowflakes.set(i, new Snowflake(nx, ny, s.speed, s.radius, s.phase, s.alpha));
        }

        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.life -= dt;
            if (p.life <= 0) {
                it.remove();
            } else {
                p.x += p.vx * dt;
                p.y += p.vy * dt;
                p.vy += 22 * dt;
            }
        }
    }

    private void updateSleigh(double dt) {
        boolean victory = village != null && village.getState() == SimulationState.VICTORY;
        if (victory) {
            sleighX += dt * 0.22;
            if (sleighX > 1.25) {
                sleighX = -0.25;
            }
        } else if (sleighCooldown > 0) {
            sleighCooldown -= dt;
        } else {
            sleighX += dt * 0.12;
            if (sleighX > 1.25) {
                sleighX = -0.25;
                sleighCooldown = 14.0;
            }
        }
    }

    private void drawSkyAndAurora(GraphicsContext g, double w, double h) {
        LinearGradient sky = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#040b1a")),
                new Stop(0.32, Color.web("#0a1936")),
                new Stop(0.68, Color.web("#11264c")),
                new Stop(1.0, Color.web("#163058"))
        );
        g.setFill(sky);
        g.fillRect(0, 0, w, h);

        // Étoiles scintillantes
        for (Star st : stars) {
            double twinkle = Math.clamp(0.55 + 0.45 * Math.sin(animTime * 2.2 + st.phase), 0.10, 1.0);
            g.setFill(Color.color(0.92, 0.96, 1.0, twinkle * 0.85));
            double r = st.radius * (0.85 + 0.25 * twinkle);
            g.fillOval(st.xNorm * w, st.yNorm * h, r, r);
        }

        // Aurore boréale ondulante
        for (int band = 0; band < 3; band++) {
            Color c = switch (band) {
                case 0 -> Color.color(0.18, 0.88, 0.65, 0.13);
                case 1 -> Color.color(0.38, 0.78, 0.98, 0.10);
                default -> Color.color(0.65, 0.48, 0.96, 0.09);
            };
            g.setStroke(c);
            g.setLineWidth(24 - band * 5);
            g.beginPath();
            double baseY = h * (0.09 + band * 0.032);
            for (double x = 0; x <= w; x += 24) {
                double y = baseY + Math.sin(x * 0.008 + animTime * (0.45 + band * 0.15) + band) * 16;
                if (x == 0) g.moveTo(x, y);
                else g.lineTo(x, y);
            }
            g.stroke();
        }
    }

    private void drawMoon(GraphicsContext g, double w, double h) {
        boolean mating = village != null && village.getLycanthropeColony().isMatingSeason();
        double mx = w * 0.85;
        double my = h * 0.11;
        double r = 22;

        Color haloColor = mating ? Color.color(0.70, 0.52, 1.0, 0.42) : Color.color(0.82, 0.90, 1.0, 0.25);
        g.setFill(new RadialGradient(0, 0, mx, my, r * 3.0, false, CycleMethod.NO_CYCLE,
                new Stop(0, haloColor), new Stop(1, Color.TRANSPARENT)));
        g.fillOval(mx - r * 3.0, my - r * 3.0, r * 6.0, r * 6.0);

        g.setFill(mating ? Color.web("#ede9fe") : Color.web("#f8fafc"));
        g.fillOval(mx - r, my - r, r * 2, r * 2);
        g.setFill(Color.color(0.75, 0.80, 0.90, 0.35));
        g.fillOval(mx - 8, my - 7, 7, 7);
        g.fillOval(mx + 4, my + 3, 5, 5);
    }

    private void drawSleigh(GraphicsContext g, double w, double h) {
        if (sleighX < -0.20 || sleighX > 1.20) {
            return;
        }
        double x = sleighX * w;
        double y = h * 0.14 + Math.sin(animTime * 2.5) * 8;

        // Traînée magique dorée
        for (int i = 0; i < 8; i++) {
            double alpha = (8 - i) / 14.0;
            g.setFill(Color.color(1.0, 0.86, 0.45, alpha));
            g.fillOval(x - 16 - i * 11, y + 6 + Math.sin(animTime * 4 + i) * 3, 4.5 - i * 0.3, 4.5 - i * 0.3);
        }

        // Traîneau + rennes stylisés
        g.setStroke(Color.web("#ffd97d"));
        g.setLineWidth(2.0);
        g.strokeLine(x + 8, y + 4, x + 52, y + 2);

        g.setFill(Color.web("#e63946"));
        g.fillRoundRect(x - 12, y - 3, 24, 10, 4, 4);
        g.setFill(Color.web("#ffd97d"));
        g.fillOval(x - 5, y - 10, 9, 9);

        // 2 rennes devant
        g.setFill(Color.web("#c68b59"));
        g.fillOval(x + 28, y - 4, 12, 7);
        g.fillOval(x + 48, y - 6, 12, 7);
        g.setFill(Color.web("#ff3b4e"));
        g.fillOval(x + 60, y - 5, 4, 4); // Nez de Rudolphe
    }

    private void drawMountainsAndGround(GraphicsContext g, double w, double h) {
        // Montagnes lointaines
        g.setFill(Color.web("#12264a"));
        g.fillPolygon(
                new double[]{0, w * 0.14, w * 0.30, w * 0.46, w * 0.65, w * 0.82, w, w, 0},
                new double[]{h * 0.30, h * 0.15, h * 0.27, h * 0.13, h * 0.25, h * 0.14, h * 0.28, h * 0.36, h * 0.36},
                9);

        // Sol enneigé principal
        LinearGradient snowGround = new LinearGradient(
                0, 0.26, 0, 1.0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1b355e")),
                new Stop(0.25, Color.web("#213f6e")),
                new Stop(1.0, Color.web("#193259"))
        );
        g.setFill(snowGround);
        g.fillRect(0, h * 0.26, w, h * 0.74);

        // Collines douces enneigées
        g.setFill(Color.color(0.84, 0.92, 1.0, 0.10));
        g.fillOval(-w * 0.1, h * 0.24, w * 0.65, h * 0.22);
        g.fillOval(w * 0.45, h * 0.22, w * 0.65, h * 0.22);
        g.fillOval(w * 0.15, h * 0.62, w * 0.75, h * 0.35);

        // Sapins de bordure et forêt des loups
        double[][] treePositions = {
                {0.04, 0.30, 0.9}, {0.07, 0.38, 1.0}, {0.03, 0.66, 0.9},
                {0.23, 0.32, 0.85}, {0.78, 0.33, 0.85}, {0.96, 0.34, 1.0},
                {0.95, 0.67, 0.95}, {0.61, 0.86, 0.9}, {0.82, 0.89, 0.85},
                {0.31, 0.88, 0.9}, {0.06, 0.89, 1.0}
        };
        for (int i = 0; i < treePositions.length; i++) {
            drawPineTree(g, treePositions[i][0] * w, treePositions[i][1] * h, 24 * treePositions[i][2], i);
        }
    }

    private void drawPineTree(GraphicsContext g, double x, double y, double size, int seed) {
        g.setFill(Color.web("#4a2f1d"));
        g.fillRect(x - 3, y, 6, size * 0.3);

        Color darkGreen = Color.web("#144d3f");
        Color snowTip = Color.web("#dceeff");
        for (int layer = 0; layer < 3; layer++) {
            double ly = y - layer * size * 0.34;
            double lw = size * (0.68 - layer * 0.14);
            double lh = size * 0.50;
            g.setFill(darkGreen);
            g.fillPolygon(new double[]{x, x - lw, x + lw}, new double[]{ly - lh, ly, ly}, 3);
            g.setFill(snowTip);
            g.fillPolygon(new double[]{x, x - lw * 0.42, x + lw * 0.42}, new double[]{ly - lh, ly - lh * 0.56, ly - lh * 0.56}, 3);
        }

        // Petite guirlande clignotante
        if ((seed + (int) (animTime * 2)) % 3 == 0) {
            g.setFill(Color.web("#ffd97d"));
            g.fillOval(x - 4, y - size * 0.35, 3.5, 3.5);
        }
    }

    private void layoutBuildings(double w, double h) {
        int extraIdx = 0;
        for (BuildingSlot slot : slots) {
            double[] pos = normPositionFor(slot.building, extraIdx);
            if (pos[2] > 0.5) {
                extraIdx++;
            }
            slot.cx = pos[0] * w;
            slot.cy = pos[1] * h;
            slot.w = Math.max(70, Math.min(96, w * 0.095));
            slot.h = Math.max(54, Math.min(74, h * 0.10));
        }
    }

    private double[] normPositionFor(Building b, int extraIdx) {
        if (b instanceof School) return new double[]{0.14, 0.30, 0};
        if (b instanceof SantaHouse) return new double[]{0.35, 0.27, 0};
        if (b instanceof ClockTower) return new double[]{0.51, 0.25, 0};
        if (b instanceof Workshop) return new double[]{0.68, 0.29, 0};
        if (b instanceof PostOffice) return new double[]{0.86, 0.31, 0};

        if (b instanceof Cottage) return new double[]{0.13, 0.55, 0};
        if (b instanceof Confectionery) return new double[]{0.31, 0.53, 0};
        if (b instanceof Shop) return new double[]{0.69, 0.53, 0};
        if (b instanceof Reserve) return new double[]{0.87, 0.55, 0};

        if (b instanceof Playground) return new double[]{0.48, 0.78, 0};
        if (b instanceof Enclosure<?> enc) {
            if (enc.getCreatureType() == Reindeer.class) {
                return new double[]{0.16, 0.80, 0};
            }
            String lower = b.getName().toLowerCase(Locale.ROOT);
            if (lower.contains("solitaire") || lower.contains("clairière")) {
                return new double[]{0.88, 0.80, 0};
            }
            return new double[]{0.72, 0.80, 0};
        }

        double col = 0.20 + (extraIdx % 4) * 0.20;
        double row = 0.42 + (extraIdx / 4) * 0.18;
        return new double[]{col, row, 1};
    }

    private void drawPathsAndCentralTree(GraphicsContext g, double w, double h) {
        double hubX = w * 0.50;
        double hubY = h * 0.52;

        // Chemins enneigés vers la place centrale
        g.setStroke(Color.color(0.75, 0.87, 1.0, 0.18));
        g.setLineWidth(14);
        g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        for (BuildingSlot slot : slots) {
            g.strokeLine(hubX, hubY, slot.cx, slot.cy + 14);
        }

        // Place centrale pavée + Grand Sapin de Noël
        g.setFill(Color.color(0.10, 0.20, 0.38, 0.72));
        g.fillOval(hubX - 58, hubY - 30, 116, 60);
        g.setStroke(Color.color(0.96, 0.78, 0.42, 0.35));
        g.setLineWidth(1.5);
        g.strokeOval(hubX - 58, hubY - 30, 116, 60);

        drawGrandChristmasTree(g, hubX, hubY + 8);
    }

    private void drawGrandChristmasTree(GraphicsContext g, double x, double y) {
        g.setFill(Color.web("#5b3822"));
        g.fillRect(x - 5, y - 4, 10, 14);

        for (int i = 0; i < 4; i++) {
            double ly = y - 6 - i * 15;
            double lw = 30 - i * 5.5;
            double lh = 24;
            g.setFill(i % 2 == 0 ? Color.web("#176b50") : Color.web("#1d8262"));
            g.fillPolygon(new double[]{x, x - lw, x + lw}, new double[]{ly - lh, ly, ly}, 3);
        }

        // Guirlandes colorées animées
        Color[] ornaments = {
                Color.web("#ff5c6c"), Color.web("#ffd97d"),
                Color.web("#7fd8ff"), Color.web("#f472b6")
        };
        for (int i = 0; i < 8; i++) {
            double oy = y - 12 - (i * 6.5);
            double ox = x + Math.sin(i * 1.9) * (20 - i * 1.8);
            double pulse = 0.65 + 0.35 * Math.sin(animTime * 4.0 + i);
            g.setFill(ornaments[i % ornaments.length].deriveColor(0, 1, pulse, 1));
            g.fillOval(ox - 2.8, oy - 2.8, 5.6, 5.6);
        }

        // Étoile sommitale dorée
        double starGlow = 12 + 3 * Math.sin(animTime * 3.0);
        g.setFill(new RadialGradient(0, 0, x, y - 76, starGlow, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.color(1.0, 0.88, 0.45, 0.65)),
                new Stop(1, Color.TRANSPARENT)));
        g.fillOval(x - starGlow, y - 76 - starGlow, starGlow * 2, starGlow * 2);
        VillageIcons.drawStar(g, x, y - 76, 9, 4, 5, Color.web("#ffd97d"));
    }

    private void drawBuildings(GraphicsContext g, double w, double h) {
        for (BuildingSlot slot : slots) {
            Building b = slot.building;
            boolean isSelected = b == selectedBuilding;
            boolean isHovered = b == hoveredBuilding;
            double cy = isHovered ? slot.cy - 3 : slot.cy;

            // Ombre portée
            g.setFill(Color.color(0, 0, 0, 0.35));
            g.fillOval(slot.cx - slot.w * 0.48, cy + slot.h * 0.36, slot.w * 0.96, 16);

            // Halo de sélection ou de survol
            if (isSelected || isHovered) {
                Color halo = isSelected ? Color.color(0.96, 0.78, 0.42, 0.45) : Color.color(0.50, 0.85, 1.0, 0.32);
                g.setStroke(halo);
                g.setLineWidth(isSelected ? 3.5 : 2.2);
                g.strokeOval(slot.cx - slot.w * 0.56, cy - slot.h * 0.52, slot.w * 1.12, slot.h * 1.06);
            }

            drawBuildingArchitecture(g, b, slot.cx, cy, slot.w, slot.h);
            drawBuildingOccupantTokens(g, b, slot.cx, cy, slot.w, slot.h);
            drawBuildingBadges(g, b, slot.cx, cy, slot.w, slot.h, isSelected);
        }
    }

    private void drawBuildingArchitecture(GraphicsContext g, Building b, double cx, double cy, double w, double h) {
        if (b instanceof ClockTower ct) {
            // Tour haute avec cadran horloge synchronisé
            double tw = w * 0.54;
            double th = h * 1.18;
            g.setFill(Color.web("#334a73"));
            g.fillRoundRect(cx - tw / 2, cy - th * 0.35, tw, th * 0.75, 6, 6);
            g.setFill(Color.web("#b51f31"));
            g.fillPolygon(
                    new double[]{cx, cx - tw * 0.64, cx + tw * 0.64},
                    new double[]{cy - th * 0.74, cy - th * 0.34, cy - th * 0.34}, 3);
            double r = tw * 0.34;
            double clockY = cy - th * 0.10;
            g.setFill(Color.web("#fff7e0"));
            g.fillOval(cx - r, clockY - r, r * 2, r * 2);
            g.setStroke(Color.web("#f6c86a"));
            g.setLineWidth(2.2);
            g.strokeOval(cx - r, clockY - r, r * 2, r * 2);
            // Aiguilles
            int hour = ct.getCurrentTime().getHour() % 12;
            int min = ct.getCurrentTime().getMinute();
            double hAng = Math.toRadians((hour + min / 60.0) * 30.0 - 90.0);
            double mAng = Math.toRadians(min * 6.0 - 90.0);
            g.setStroke(Color.web("#1e293b"));
            g.setLineWidth(1.8);
            g.strokeLine(cx, clockY, cx + Math.cos(hAng) * r * 0.55, clockY + Math.sin(hAng) * r * 0.55);
            g.setLineWidth(1.3);
            g.strokeLine(cx, clockY, cx + Math.cos(mAng) * r * 0.78, clockY + Math.sin(mAng) * r * 0.78);
            return;
        }

        if (b instanceof Playground) {
            // Patinoire ovale lumineuse
            g.setFill(Color.web("#7fd8ff"));
            g.fillOval(cx - w * 0.50, cy - h * 0.25, w, h * 0.66);
            g.setFill(Color.color(1, 1, 1, 0.35));
            g.fillOval(cx - w * 0.38, cy - h * 0.16, w * 0.55, h * 0.30);
            g.setStroke(Color.web("#dbeafe"));
            g.setLineWidth(2.4);
            g.strokeOval(cx - w * 0.50, cy - h * 0.25, w, h * 0.66);
            return;
        }

        if (b instanceof Enclosure<?> enc) {
            if (enc.getCreatureType() == Lycanthrope.class) {
                // Tanière rocheuse + clairière lunaire
                g.setFill(Color.web("#2b264a"));
                g.fillOval(cx - w * 0.52, cy - h * 0.22, w * 1.04, h * 0.66);
                g.setStroke(Color.web("#a78bfa"));
                g.setLineWidth(1.8);
                g.strokeOval(cx - w * 0.52, cy - h * 0.22, w * 1.04, h * 0.66);
                // Rocher / grotte
                g.setFill(Color.web("#475569"));
                g.fillPolygon(
                        new double[]{cx - w * 0.28, cx, cx + w * 0.28},
                        new double[]{cy + h * 0.18, cy - h * 0.36, cy + h * 0.18}, 3);
                g.setFill(Color.web("#0f172a"));
                g.fillOval(cx - w * 0.11, cy - h * 0.02, w * 0.22, h * 0.22);
            } else {
                // Écurie des Rennes
                g.setFill(Color.web("#7c4a27"));
                g.fillRoundRect(cx - w * 0.40, cy - h * 0.18, w * 0.80, h * 0.56, 6, 6);
                g.setFill(Color.web("#9f2b36"));
                g.fillPolygon(
                        new double[]{cx, cx - w * 0.48, cx + w * 0.48},
                        new double[]{cy - h * 0.52, cy - h * 0.16, cy - h * 0.16}, 3);
                g.setFill(Color.web("#f6c86a"));
                g.fillRect(cx - 8, cy + 2, 16, h * 0.34);
            }
            return;
        }

        // Bâtiments de type chalet / atelier / boutique / maison
        Color wallColor;
        Color roofColor;
        if (b instanceof SantaHouse) {
            wallColor = Color.web("#991b2e");
            roofColor = Color.web("#f6c86a");
        } else if (b instanceof Workshop) {
            wallColor = Color.web("#8a5430");
            roofColor = Color.web("#c83344");
        } else if (b instanceof PostOffice) {
            wallColor = Color.web("#254a80");
            roofColor = Color.web("#e2e8f0");
        } else if (b instanceof Reserve) {
            wallColor = Color.web("#2b5670");
            roofColor = Color.web("#93c5fd");
        } else if (b instanceof Confectionery) {
            wallColor = Color.web("#9c5834");
            roofColor = Color.web("#fbcfe8");
        } else if (b instanceof Cottage) {
            wallColor = Color.web("#5b3b24");
            roofColor = Color.web("#26a674");
        } else if (b instanceof Shop) {
            wallColor = Color.web("#6b2f63");
            roofColor = Color.web("#fb7185");
        } else if (b instanceof School) {
            wallColor = Color.web("#3b3575");
            roofColor = Color.web("#a78bfa");
        } else {
            wallColor = Color.web("#334155");
            roofColor = Color.web("#64748b");
        }

        double bw = w * 0.78;
        double bh = h * 0.54;
        g.setFill(wallColor);
        g.fillRoundRect(cx - bw / 2, cy - bh * 0.25, bw, bh, 6, 6);

        // Toit avec bordure neigeuse
        g.setFill(roofColor);
        g.fillPolygon(
                new double[]{cx, cx - bw * 0.62, cx + bw * 0.62},
                new double[]{cy - h * 0.56, cy - bh * 0.20, cy - bh * 0.20}, 3);
        g.setStroke(Color.web("#eef6ff"));
        g.setLineWidth(2.6);
        g.strokeLine(cx - bw * 0.62, cy - bh * 0.20, cx, cy - h * 0.56);
        g.strokeLine(cx, cy - h * 0.56, cx + bw * 0.62, cy - bh * 0.20);

        // Fenêtres illuminées chaudement
        double winFlicker = 0.85 + 0.15 * Math.sin(animTime * 3.0 + cx);
        g.setFill(Color.color(1.0, 0.85, 0.42, winFlicker));
        g.fillRoundRect(cx - bw * 0.30, cy - bh * 0.02, bw * 0.18, bh * 0.28, 3, 3);
        g.fillRoundRect(cx + bw * 0.12, cy - bh * 0.02, bw * 0.18, bh * 0.28, 3, 3);

        // Porte
        g.setFill(Color.web("#3b2314"));
        g.fillRoundRect(cx - bw * 0.08, cy + bh * 0.22, bw * 0.16, bh * 0.48, 3, 3);
    }

    private void drawBuildingOccupantTokens(GraphicsContext g, Building b, double cx, double cy, double w, double h) {
        List<Character> occupants = b.getOccupants();
        int maxShow = Math.min(occupants.size(), 6);
        for (int i = 0; i < maxShow; i++) {
            Character c = occupants.get(i);
            double angle = (i - (maxShow - 1) / 2.0) * 0.45;
            double ox = cx + Math.sin(angle) * (w * 0.42) + Math.sin(animTime * 2 + i) * 1.5;
            double oy = cy + h * 0.35 + Math.cos(angle) * 4;
            Color col = VillageIcons.characterAccentColor(c);
            g.setFill(col);
            g.fillOval(ox - 4.5, oy - 4.5, 9, 9);
            g.setStroke(Color.web("#060f21"));
            g.setLineWidth(1.2);
            g.strokeOval(ox - 4.5, oy - 4.5, 9, 9);
        }
    }

    private void drawBuildingBadges(GraphicsContext g, Building b, double cx, double cy, double w, double h, boolean isSelected) {
        // Nom court dans une pilule sombre
        String label = shortName(b.getName());
        g.setFont(Font.font("Inter", FontWeight.BOLD, 10.5));
        double pillW = Math.max(82, label.length() * 6.0 + 16);
        double pillY = cy + h * 0.47;

        g.setFill(isSelected ? Color.web("#253c6b") : Color.color(0.04, 0.09, 0.20, 0.88));
        g.fillRoundRect(cx - pillW / 2, pillY, pillW, 18, 9, 9);
        g.setStroke(isSelected ? Color.web("#ffd97d") : Color.color(0.65, 0.83, 1.0, 0.28));
        g.setLineWidth(1.1);
        g.strokeRoundRect(cx - pillW / 2, pillY, pillW, 18, 9, 9);

        g.setFill(isSelected ? Color.web("#ffe8a8") : Color.web("#edf4ff"));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(label, cx, pillY + 9);

        // Badge propreté en haut à droite
        if (b.getCapacity() > 0 || b instanceof Reserve) {
            CleanlinessLevel cl = b.getCleanliness();
            Color badgeColor = switch (cl) {
                case GOOD -> Color.web("#26a674");
                case FAIR -> Color.web("#f59e0b");
                case POOR -> Color.web("#ef4759");
            };
            double bx = cx + w * 0.36;
            double by = cy - h * 0.42;
            if (cl == CleanlinessLevel.POOR) {
                double pulse = 7.5 + Math.sin(animTime * 6.0) * 1.6;
                g.setFill(Color.color(0.94, 0.28, 0.35, 0.35));
                g.fillOval(bx - pulse, by - pulse, pulse * 2, pulse * 2);
            }
            g.setFill(badgeColor);
            g.fillOval(bx - 5.5, by - 5.5, 11, 11);
            g.setStroke(Color.web("#060f21"));
            g.setLineWidth(1.2);
            g.strokeOval(bx - 5.5, by - 5.5, 11, 11);
        }

        // Compteur d'occupation ou stock en haut à gauche
        if (b instanceof Reserve r) {
            drawCounterBadge(g, cx - w * 0.34, cy - h * 0.42, r.getTotalFoodCount() + "/" + r.getMaxFoodCapacity(), Color.web("#38bdf8"));
        } else if (b.getCapacity() > 0) {
            drawCounterBadge(g, cx - w * 0.34, cy - h * 0.42, b.getOccupantsCount() + "/" + b.getCapacity(), Color.web("#a5d4ff"));
        }
    }

    private void drawCounterBadge(GraphicsContext g, double x, double y, String text, Color accent) {
        g.setFont(Font.font("JetBrainsMono Nerd Font", FontWeight.BOLD, 9.5));
        double bw = text.length() * 6.2 + 10;
        g.setFill(Color.color(0.04, 0.09, 0.20, 0.90));
        g.fillRoundRect(x - bw / 2, y - 8, bw, 16, 8, 8);
        g.setStroke(accent.deriveColor(0, 1, 1, 0.65));
        g.setLineWidth(1.0);
        g.strokeRoundRect(x - bw / 2, y - 8, bw, 16, 8, 8);
        g.setFill(Color.web("#f8fbff"));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(text, x, y);
    }

    private void drawOutdoorCharacters(GraphicsContext g, double w, double h) {
        if (village == null) return;
        int outsideIdx = 0;
        for (Character c : village.getCharacters()) {
            if (!c.isAlive() || c.getOccupes() != null) continue;
            double ox = w * 0.43 + (outsideIdx % 4) * 34 + Math.sin(animTime * 1.6 + outsideIdx) * 3;
            double oy = h * 0.61 + (outsideIdx / 4) * 26;
            if (c instanceof LivingSnowman) {
                // Bonhomme de neige Olaf dessiné sur la place
                g.setFill(Color.web("#f0f8ff"));
                g.fillOval(ox - 7, oy - 2, 14, 13);
                g.fillOval(ox - 5, oy - 11, 10, 10);
                g.setFill(Color.web("#fb923c"));
                g.fillPolygon(new double[]{ox, ox + 7, ox}, new double[]{oy - 7, oy - 6, oy - 5}, 3);
                g.setFont(Font.font("Inter", FontWeight.BOLD, 9.5));
                g.setFill(Color.web("#bae6fd"));
                g.setTextAlign(TextAlignment.CENTER);
                g.fillText(c.getName(), ox, oy + 19);
            } else {
                Color col = VillageIcons.characterAccentColor(c);
                g.setFill(col);
                g.fillOval(ox - 5.5, oy - 5.5, 11, 11);
                g.setStroke(Color.WHITE);
                g.setLineWidth(1.2);
                g.strokeOval(ox - 5.5, oy - 5.5, 11, 11);
            }
            outsideIdx++;
        }
    }

    private void drawSnow(GraphicsContext g, double w, double h) {
        for (Snowflake s : snowflakes) {
            g.setFill(Color.color(0.94, 0.98, 1.0, s.alpha));
            g.fillOval(s.x % (w + 16), s.y, s.radius, s.radius);
        }
    }

    private void drawEffectParticles(GraphicsContext g) {
        for (Particle p : particles) {
            double alpha = Math.max(0.0, p.life / p.maxLife);
            Color c = Color.color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alpha);
            if (p.star) {
                VillageIcons.drawStar(g, p.x, p.y, p.size * 1.4, p.size * 0.6, 5, c);
            } else {
                g.setFill(c);
                g.fillOval(p.x - p.size / 2, p.y - p.size / 2, p.size, p.size);
            }
        }
    }

    private static String shortName(String name) {
        if (name == null) return "Bâtiment";
        if (name.contains("Atelier")) return "Atelier des Lutins";
        if (name.contains("Poste")) return "Poste Polaire";
        if (name.contains("Garde-Manger")) return "Réserve Secrète";
        if (name.contains("Confiserie")) return "Confiserie";
        if (name.contains("Chalet")) return "Chalet Sieste";
        if (name.contains("Patinoire")) return "Patinoire";
        if (name.contains("Boutique")) return "Boutique Jouets";
        if (name.contains("École")) return "École de Magie";
        if (name.contains("Écurie")) return "Écurie Rennes";
        if (name.contains("Tanière")) return "Tanière Loups";
        if (name.contains("Clairière")) return "Clairière Solitaires";
        if (name.contains("Santa")) return "Maison Père Noël";
        if (name.contains("Clock")) return "Tour Horloge";
        return name.length() <= 18 ? name : name.substring(0, 16) + "…";
    }
}
