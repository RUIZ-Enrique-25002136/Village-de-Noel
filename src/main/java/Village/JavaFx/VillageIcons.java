package Village.JavaFx;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.*;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.Character.Types.*;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Fabrique d'icônes vectorielles et de libellés français pour l'interface JavaFX
 * du Village de Noël (indépendante des polices emoji du système).
 */
public final class VillageIcons {

    /**
     * Identifiants des icônes vectorielles d'actions de l'interface.
     */
    public enum ActionKind {
        /** Icône de nettoyage / coup de balai. */
        CLEAN,
        /** Icône de ravitaillement / biscuit. */
        FEED,
        /** Icône de boost de magie (étoile). */
        BOOST,
        /** Icône de transfert de personnage. */
        TRANSFER,
        /** Icône d'apaisement nocturne (croissant de lune). */
        SOOTHE,
        /** Icône de blague de Noël. */
        JOKE,
        /** Icône d'avancement au tour suivant. */
        NEXT_TICK,
        /** Icône d'activation de l'IA automatique. */
        AUTO_AI,
        /** Icône de réinitialisation de partie. */
        RESET
    }

    private VillageIcons() {
    }

    /**
     * Crée une icône de fenêtre vectorielle (étoile dorée sur médaillon polaire).
     *
     * @return l'image générée pour l'icône de la fenêtre
     */
    public static Image createWindowIcon() {
        int size = 64;
        WritableImage img = new WritableImage(size, size);
        PixelWriter pw = img.getPixelWriter();
        double cx = size / 2.0;
        double cy = size / 2.0;
        double rOuter = 29.0;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                double dx = x - cx;
                double dy = y - cy;
                double dist = Math.hypot(dx, dy);
                if (dist <= rOuter) {
                    if (dist >= rOuter - 2.2) {
                        pw.setColor(x, y, Color.web("#f6c86a"));
                    } else {
                        double starDist = starDistance(dx, dy, 17.0, 7.2, 5);
                        if (starDist <= 0) {
                            pw.setColor(x, y, Color.web("#ffd97d"));
                        } else {
                            pw.setColor(x, y, Color.web("#0d1d3a"));
                        }
                    }
                } else {
                    pw.setColor(x, y, Color.TRANSPARENT);
                }
            }
        }
        return img;
    }

    private static double starDistance(double x, double y, double rOut, double rIn, int points) {
        double angle = Math.atan2(y, x) + Math.PI / 2.0;
        double sector = Math.PI / points;
        double a = ((angle % (2 * sector)) + 2 * sector) % (2 * sector);
        if (a > sector) {
            a = 2 * sector - a;
        }
        double p1x = rOut;
        double p1y = 0;
        double p2x = rIn * Math.cos(sector);
        double p2y = rIn * Math.sin(sector);
        double px = Math.hypot(x, y) * Math.cos(a);
        double py = Math.hypot(x, y) * Math.sin(a);
        return (px - p1x) * (p2y - p1y) - (py - p1y) * (p2x - p1x);
    }

    /**
     * Retourne le libellé français de la catégorie d'un bâtiment.
     *
     * @param b bâtiment concerné (peut être {@code null})
     * @return libellé lisible de la catégorie
     */
    public static String buildingCategoryLabel(Building b) {
        if (b == null) return "Bâtiment";
        if (b instanceof ClockTower) return "Tour de l'Horloge";
        if (b instanceof SantaHouse) return "Maison du Père Noël";
        if (b instanceof Workshop) return "Atelier de Jouets";
        if (b instanceof PostOffice) return "Poste Polaire";
        if (b instanceof Reserve) return "Réserve Alimentaire";
        if (b instanceof Confectionery) return "Confiserie & Réfectoire";
        if (b instanceof Cottage) return "Chalet de Repos";
        if (b instanceof Playground) return "Patinoire & Loisirs";
        if (b instanceof Shop) return "Boutique de Noël";
        if (b instanceof School) return "École de Magie";
        if (b instanceof Enclosure<?> enc) {
            if (enc.getCreatureType() == Reindeer.class) return "Écurie des Rennes";
            if (enc.getCreatureType() == Lycanthrope.class) return "Enclos des Lycanthropes";
            return "Enclos des Créatures";
        }
        return b.getClass().getSimpleName();
    }

    /**
     * Retourne la couleur d'accent associée au type d'un bâtiment.
     *
     * @param b bâtiment concerné
     * @return couleur d'accent JavaFX
     */
    public static Color buildingAccentColor(Building b) {
        if (b instanceof ClockTower) return Color.web("#ffd97d");
        if (b instanceof SantaHouse) return Color.web("#ef4759");
        if (b instanceof Workshop) return Color.web("#f59e0b");
        if (b instanceof PostOffice) return Color.web("#60a5fa");
        if (b instanceof Reserve) return Color.web("#38bdf8");
        if (b instanceof Confectionery) return Color.web("#fb7185");
        if (b instanceof Cottage) return Color.web("#34d399");
        if (b instanceof Playground) return Color.web("#7fd8ff");
        if (b instanceof Shop) return Color.web("#f472b6");
        if (b instanceof School) return Color.web("#c084fc");
        if (b instanceof Enclosure<?> enc) {
            return enc.getCreatureType() == Reindeer.class
                    ? Color.web("#d97706")
                    : Color.web("#a78bfa");
        }
        return Color.web("#7fd8ff");
    }

    /**
     * Retourne le libellé français du rôle d'un personnage.
     *
     * @param c personnage concerné (peut être {@code null})
     * @return libellé lisible du rôle
     */
    public static String characterRoleLabel(Character c) {
        if (c == null) return "Habitant";
        if (c instanceof PranksterElfDecorator) return "Lutin Farceur";
        if (c instanceof PostalElf) return "Lutin Postier";
        if (c instanceof ChristmasElf) return "Lutin de Noël";
        if (c instanceof ChristmasFairy) return "Fée de Noël";
        if (c instanceof ChildVisitor) return "Enfant Visiteur";
        if (c instanceof LivingSnowman) return "Bonhomme de Neige";
        if (c instanceof NorthernSpirit) return "Esprit du Nord";
        if (c instanceof Reindeer) return "Renne du Traîneau";
        if (c instanceof Lycanthrope) return "Lycanthrope";
        return c.getClass().getSimpleName();
    }

    /**
     * Retourne la couleur d'accent associée au type d'un personnage.
     *
     * @param c personnage concerné
     * @return couleur d'accent JavaFX
     */
    public static Color characterAccentColor(Character c) {
        if (c instanceof PranksterElfDecorator) return Color.web("#fb923c");
        if (c instanceof PostalElf) return Color.web("#60a5fa");
        if (c instanceof ChristmasElf) return Color.web("#34d399");
        if (c instanceof ChristmasFairy) return Color.web("#f472b6");
        if (c instanceof ChildVisitor) return Color.web("#fbbf24");
        if (c instanceof LivingSnowman) return Color.web("#7fd8ff");
        if (c instanceof NorthernSpirit) return Color.web("#38bdf8");
        if (c instanceof Reindeer) return Color.web("#d97706");
        if (c instanceof Lycanthrope) return Color.web("#a78bfa");
        return Color.web("#cbd5e1");
    }

    /**
     * Retourne le libellé français d'un aliment.
     *
     * @param food aliment concerné (peut être {@code null})
     * @return libellé lisible en français
     */
    public static String foodLabel(Food food) {
        if (food == null) return "Inconnu";
        return switch (food) {
            case COOKIE -> "Sablés de Noël";
            case HOT_CHOCOLATE -> "Chocolat chaud";
            case MARSHMALLOW -> "Guimauves";
            case OATMEAL -> "Porridge hivernal";
            case CANDY_CANE -> "Sucre d'orge";
            case CANDY -> "Friandises";
        };
    }

    /**
     * Retourne la couleur thématique associée à un aliment.
     *
     * @param food aliment concerné (peut être {@code null})
     * @return couleur JavaFX associée
     */
    public static Color foodColor(Food food) {
        if (food == null) return Color.web("#94a3b8");
        return switch (food) {
            case COOKIE -> Color.web("#f59e0b");
            case HOT_CHOCOLATE -> Color.web("#b45309");
            case MARSHMALLOW -> Color.web("#f8fafc");
            case OATMEAL -> Color.web("#fde047");
            case CANDY_CANE -> Color.web("#fb7185");
            case CANDY -> Color.web("#c084fc");
        };
    }

    /**
     * Retourne le libellé français d'un niveau de propreté.
     *
     * @param level niveau de propreté (peut être {@code null})
     * @return libellé lisible en français
     */
    public static String cleanlinessLabel(CleanlinessLevel level) {
        if (level == null) return "Inconnu";
        return switch (level) {
            case GOOD -> "Propre";
            case FAIR -> "Poussiéreux";
            case POOR -> "Sale !";
        };
    }

    /**
     * Crée le médaillon vectoriel affiché dans la barre d'en-tête.
     *
     * @param size diamètre du médaillon en pixels
     * @return nœud JavaFX dessiné
     */
    public static Node createHeaderEmblem(double size) {
        Canvas c = new Canvas(size, size);
        GraphicsContext g = c.getGraphicsContext2D();
        double cx = size / 2.0;
        double cy = size / 2.0;
        double r = size * 0.45;
        g.setFill(Color.web("#162c54"));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setStroke(Color.web("#f6c86a"));
        g.setLineWidth(1.8);
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);
        drawStar(g, cx, cy, size * 0.28, size * 0.12, 5, Color.web("#ffd97d"));
        return c;
    }

    /**
     * Crée une icône vectorielle stylisée représentant un bâtiment.
     *
     * @param b    bâtiment à illustrer
     * @param size taille du carré en pixels
     * @return nœud JavaFX dessiné
     */
    public static Node createBuildingIcon(Building b, double size) {
        Canvas c = new Canvas(size, size);
        GraphicsContext g = c.getGraphicsContext2D();
        Color accent = buildingAccentColor(b);
        double pad = size * 0.08;
        g.setFill(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.18));
        g.fillRoundRect(pad, pad, size - pad * 2, size - pad * 2, size * 0.28, size * 0.28);
        g.setStroke(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.65));
        g.setLineWidth(1.3);
        g.strokeRoundRect(pad, pad, size - pad * 2, size - pad * 2, size * 0.28, size * 0.28);

        double cx = size / 2.0;
        double cy = size / 2.0;
        if (b instanceof ClockTower) {
            g.setStroke(accent);
            g.setLineWidth(1.8);
            g.strokeOval(cx - size * 0.24, cy - size * 0.24, size * 0.48, size * 0.48);
            g.strokeLine(cx, cy, cx, cy - size * 0.14);
            g.strokeLine(cx, cy, cx + size * 0.11, cy + size * 0.04);
        } else if (b instanceof SantaHouse) {
            g.setFill(accent);
            g.fillPolygon(
                    new double[]{cx, cx - size * 0.28, cx + size * 0.28},
                    new double[]{cy - size * 0.26, cy - size * 0.02, cy - size * 0.02}, 3);
            g.fillRect(cx - size * 0.20, cy - size * 0.02, size * 0.40, size * 0.24);
            g.setFill(Color.web("#ffd97d"));
            g.fillRect(cx - size * 0.06, cy + size * 0.07, size * 0.12, size * 0.15);
        } else if (b instanceof Reserve) {
            g.setFill(accent);
            g.fillRoundRect(cx - size * 0.22, cy - size * 0.18, size * 0.44, size * 0.36, 5, 5);
            g.setStroke(Color.web("#08142a"));
            g.setLineWidth(1.6);
            g.strokeLine(cx - size * 0.18, cy, cx + size * 0.18, cy);
        } else if (b instanceof PostOffice) {
            g.setStroke(accent);
            g.setLineWidth(1.8);
            g.strokeRoundRect(cx - size * 0.25, cy - size * 0.16, size * 0.50, size * 0.32, 4, 4);
            g.strokeLine(cx - size * 0.24, cy - size * 0.14, cx, cy + size * 0.04);
            g.strokeLine(cx + size * 0.24, cy - size * 0.14, cx, cy + size * 0.04);
        } else if (b instanceof Enclosure<?> enc && enc.getCreatureType() == Lycanthrope.class) {
            drawCrescentMoon(g, cx, cy, size * 0.22, accent);
        } else if (b instanceof Enclosure<?>) {
            g.setStroke(accent);
            g.setLineWidth(2.0);
            g.strokeLine(cx - size * 0.24, cy + size * 0.16, cx + size * 0.24, cy + size * 0.16);
            g.strokeLine(cx - size * 0.16, cy - size * 0.14, cx - size * 0.16, cy + size * 0.20);
            g.strokeLine(cx + size * 0.16, cy - size * 0.14, cx + size * 0.16, cy + size * 0.20);
            g.strokeLine(cx - size * 0.24, cy - size * 0.04, cx + size * 0.24, cy - size * 0.04);
        } else if (b instanceof Playground) {
            drawSnowflake(g, cx, cy, size * 0.23, accent);
        } else if (b instanceof School) {
            drawStar(g, cx, cy, size * 0.25, size * 0.11, 5, accent);
        } else if (b instanceof Confectionery) {
            g.setStroke(accent);
            g.setLineWidth(2.6);
            g.setLineCap(StrokeLineCap.ROUND);
            g.strokeArc(cx - size * 0.12, cy - size * 0.22, size * 0.24, size * 0.24, 0, 180, javafx.scene.shape.ArcType.OPEN);
            g.strokeLine(cx + size * 0.12, cy - size * 0.10, cx + size * 0.12, cy + size * 0.22);
        } else {
            g.setFill(accent);
            g.fillPolygon(
                    new double[]{cx, cx - size * 0.26, cx + size * 0.26},
                    new double[]{cy - size * 0.24, cy, cy}, 3);
            g.fillRect(cx - size * 0.18, cy, size * 0.36, size * 0.20);
        }
        return c;
    }

    /**
     * Crée un avatar vectoriel circulaire représentant un personnage.
     *
     * @param ch   personnage à illustrer
     * @param size diamètre de l'avatar en pixels
     * @return nœud JavaFX dessiné
     */
    public static Node createCharacterAvatar(Character ch, double size) {
        Canvas c = new Canvas(size, size);
        GraphicsContext g = c.getGraphicsContext2D();
        Color accent = characterAccentColor(ch);
        double cx = size / 2.0;
        double cy = size / 2.0;
        double r = size * 0.44;
        g.setFill(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.20));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setStroke(Color.color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.78));
        g.setLineWidth(1.5);
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);

        if (ch instanceof LivingSnowman) {
            g.setFill(Color.web("#edf8ff"));
            g.fillOval(cx - size * 0.17, cy - size * 0.02, size * 0.34, size * 0.28);
            g.fillOval(cx - size * 0.12, cy - size * 0.23, size * 0.24, size * 0.22);
            g.setFill(Color.web("#fb923c"));
            g.fillOval(cx - 1.5, cy - size * 0.13, 4, 3);
        } else if (ch instanceof Lycanthrope) {
            g.setFill(accent);
            g.fillPolygon(
                    new double[]{cx - size * 0.18, cx - size * 0.10, cx - size * 0.02},
                    new double[]{cy - size * 0.06, cy - size * 0.26, cy - size * 0.08}, 3);
            g.fillPolygon(
                    new double[]{cx + size * 0.18, cx + size * 0.10, cx + size * 0.02},
                    new double[]{cy - size * 0.06, cy - size * 0.26, cy - size * 0.08}, 3);
            g.fillOval(cx - size * 0.17, cy - size * 0.12, size * 0.34, size * 0.28);
            g.setFill(Color.web("#fde047"));
            g.fillOval(cx - size * 0.08, cy - size * 0.04, 3, 3);
            g.fillOval(cx + size * 0.05, cy - size * 0.04, 3, 3);
        } else if (ch instanceof Reindeer) {
            g.setStroke(accent);
            g.setLineWidth(1.8);
            g.strokeLine(cx - size * 0.12, cy - size * 0.08, cx - size * 0.20, cy - size * 0.24);
            g.strokeLine(cx + size * 0.12, cy - size * 0.08, cx + size * 0.20, cy - size * 0.24);
            g.setFill(accent);
            g.fillOval(cx - size * 0.14, cy - size * 0.10, size * 0.28, size * 0.26);
            g.setFill(Color.web("#ef4444"));
            g.fillOval(cx - 3, cy + size * 0.04, 6, 5);
        } else if (ch instanceof ChristmasFairy || ch instanceof NorthernSpirit) {
            drawStar(g, cx, cy, size * 0.24, size * 0.10, 4, accent);
        } else if (ch instanceof ChristmasElf || ch instanceof PranksterElfDecorator) {
            g.setFill(accent);
            g.fillPolygon(
                    new double[]{cx, cx - size * 0.18, cx + size * 0.18},
                    new double[]{cy - size * 0.26, cy + size * 0.02, cy + size * 0.02}, 3);
            g.setFill(Color.web("#fde68a"));
            g.fillOval(cx - size * 0.13, cy - size * 0.01, size * 0.26, size * 0.22);
        } else {
            g.setFill(accent);
            g.fillOval(cx - size * 0.12, cy - size * 0.20, size * 0.24, size * 0.22);
            g.fillRoundRect(cx - size * 0.18, cy + size * 0.04, size * 0.36, size * 0.18, 6, 6);
        }
        return c;
    }

    /**
     * Crée une icône vectorielle pour un bouton d'action.
     *
     * @param kind  type d'icône d'action
     * @param size  taille de l'icône en pixels
     * @param color couleur de tracé et de remplissage
     * @return nœud JavaFX dessiné
     */
    public static Node createActionIcon(ActionKind kind, double size, Color color) {
        Canvas c = new Canvas(size, size);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setStroke(color);
        g.setFill(color);
        g.setLineWidth(1.8);
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineJoin(StrokeLineJoin.ROUND);

        double cx = size / 2.0;
        double cy = size / 2.0;
        switch (kind) {
            case CLEAN -> {
                g.strokeLine(cx - size * 0.24, cy - size * 0.24, cx + size * 0.10, cy + size * 0.10);
                g.fillPolygon(
                        new double[]{cx + size * 0.02, cx + size * 0.26, cx + size * 0.14},
                        new double[]{cy + size * 0.18, cy + size * 0.26, cy + size * 0.02}, 3);
            }
            case FEED -> {
                g.strokeOval(cx - size * 0.28, cy - size * 0.28, size * 0.56, size * 0.56);
                g.fillOval(cx - size * 0.10, cy - size * 0.12, 3, 3);
                g.fillOval(cx + size * 0.06, cy - size * 0.05, 3, 3);
                g.fillOval(cx - size * 0.05, cy + size * 0.08, 3, 3);
            }
            case BOOST -> drawStar(g, cx, cy, size * 0.34, size * 0.15, 5, color);
            case TRANSFER -> {
                g.strokeLine(cx - size * 0.28, cy, cx + size * 0.26, cy);
                g.strokeLine(cx + size * 0.08, cy - size * 0.18, cx + size * 0.28, cy);
                g.strokeLine(cx + size * 0.08, cy + size * 0.18, cx + size * 0.28, cy);
            }
            case SOOTHE -> drawCrescentMoon(g, cx, cy, size * 0.28, color);
            case JOKE -> {
                g.strokeRoundRect(cx - size * 0.28, cy - size * 0.24, size * 0.56, size * 0.40, 6, 6);
                g.fillOval(cx - size * 0.12, cy - size * 0.07, 3, 3);
                g.fillOval(cx, cy - size * 0.07, 3, 3);
                g.fillOval(cx + size * 0.12, cy - size * 0.07, 3, 3);
            }
            case NEXT_TICK -> {
                g.fillPolygon(
                        new double[]{cx - size * 0.24, cx + size * 0.08, cx - size * 0.24},
                        new double[]{cy - size * 0.24, cy, cy + size * 0.24}, 3);
                g.strokeLine(cx + size * 0.18, cy - size * 0.24, cx + size * 0.18, cy + size * 0.24);
            }
            case AUTO_AI -> {
                g.fillPolygon(
                        new double[]{cx - size * 0.16, cx + size * 0.24, cx - size * 0.16},
                        new double[]{cy - size * 0.24, cy, cy + size * 0.24}, 3);
            }
            case RESET -> {
                g.strokeArc(cx - size * 0.26, cy - size * 0.26, size * 0.52, size * 0.52, 40, 280, javafx.scene.shape.ArcType.OPEN);
                g.fillPolygon(
                        new double[]{cx + size * 0.26, cx + size * 0.06, cx + size * 0.24},
                        new double[]{cy - size * 0.22, cy - size * 0.20, cy - size * 0.02}, 3);
            }
        }
        return c;
    }

    /**
     * Dessine une étoile à {@code points} branches sur le contexte graphique fourni.
     *
     * @param g      contexte graphique cible
     * @param cx     abscisse du centre
     * @param cy     ordonnée du centre
     * @param outerR rayon extérieur
     * @param innerR rayon intérieur
     * @param points nombre de branches
     * @param fill   couleur de remplissage
     */
    public static void drawStar(GraphicsContext g, double cx, double cy, double outerR, double innerR, int points, Color fill) {
        int total = points * 2;
        double[] xs = new double[total];
        double[] ys = new double[total];
        for (int i = 0; i < total; i++) {
            double r = (i % 2 == 0) ? outerR : innerR;
            double angle = -Math.PI / 2.0 + i * Math.PI / points;
            xs[i] = cx + Math.cos(angle) * r;
            ys[i] = cy + Math.sin(angle) * r;
        }
        g.setFill(fill);
        g.fillPolygon(xs, ys, total);
    }

    /**
     * Dessine un flocon de neige à six branches.
     *
     * @param g      contexte graphique cible
     * @param cx     abscisse du centre
     * @param cy     ordonnée du centre
     * @param r      rayon du flocon
     * @param stroke couleur des branches
     */
    public static void drawSnowflake(GraphicsContext g, double cx, double cy, double r, Color stroke) {
        g.setStroke(stroke);
        g.setLineWidth(1.6);
        for (int i = 0; i < 3; i++) {
            double angle = i * Math.PI / 3.0;
            double dx = Math.cos(angle) * r;
            double dy = Math.sin(angle) * r;
            g.strokeLine(cx - dx, cy - dy, cx + dx, cy + dy);
        }
    }

    /**
     * Dessine un croissant de lune sur fond nocturne.
     *
     * @param g    contexte graphique cible
     * @param cx   abscisse du centre
     * @param cy   ordonnée du centre
     * @param r    rayon du croissant
     * @param fill couleur de la lune
     */
    public static void drawCrescentMoon(GraphicsContext g, double cx, double cy, double r, Color fill) {
        g.setFill(fill);
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setFill(Color.web("#0f1f3d"));
        g.fillOval(cx - r * 0.25, cy - r * 1.05, r * 1.65, r * 1.65);
    }
}
