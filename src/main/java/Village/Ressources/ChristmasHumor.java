package Village.Ressources;

import java.util.List;
import java.util.Random;

/**
 * Générateur d'humour de Noël pour animer la console du Village du Père Noël.
 * <p>
 * Contient des blagues, répliques de motivation, anecdotes de ménage,
 * commentaires sur les loups-garous et bannières de victoire/défaite.
 * </p>
 */
public final class ChristmasHumor {
    private static final List<String> JOKES = List.of(
            "Pourquoi le Père Noël a-t-il un gros ventre ? Parce qu'il ne fait jamais de sport... il fait juste des tours de cheminée !",
            "Que dit un lutin quand il fait tomber un jouet ? « Oups, c'est un cadeau surprise... en kit ! »",
            "Pourquoi les rennes aiment-ils Noël ? Parce qu'ils ont enfin le droit de griller les feux rouges dans le ciel !",
            "Quel est le comble pour un bonhomme de neige ? Avoir un coup de chaud devant la cheminée !",
            "Que fait un loup-garou de Noël à minuit ? Il hurle « AOUUUU... JOYEUX NOËL ! » devant le sapin.",
            "Pourquoi le Père Noël ne paie-t-il jamais d'impôts ? Parce que son bilan est toujours dans le rouge et blanc !",
            "Comment appelle-t-on un lutin qui refuse de travailler ? Un lutin en grève de gui !",
            "Pourquoi la Tour de l'Horloge est-elle toujours à l'heure ? Parce qu'elle a peur que le Père Noël lui offre du charbon !",
            "Qu'est-ce qu'un loup-garou mange au réveillon ? Des sablés... mais avec beaucoup de crocs !",
            "Pourquoi les fées volent-elles dans l'atelier ? Pour éviter de marcher sur les Lego qui traînent par terre !",
            "Quel est le réseau social préféré du Père Noël ? Insta-traîneau !",
            "Que dit Rudolphe quand il a le rhume ? « Mon nez clignote en mode warning ! »"
    );

    private static final List<String> BOOST_QUOTES = List.of(
            "« Ho ho ho ! Prends une double ration d'esprit de Noël, %s ! »",
            "« Allez %s, un peu de poudre de lutin et ça repart comme en 40 ! »",
            "« Le Père Noël croit en toi, %s ! (Et en ton quota de jouets.) »",
            "« Magie +1000 dans le cœur de %s... bon, techniquement +25, faut pas abuser ! »"
    );

    private static final List<String> CLEAN_QUOTES = List.of(
            "🧹 Le Père Noël sort son balai turbo : %s brille comme un sou neuf !",
            "✨ Un coup de chiffon magique sur %s : même les paillettes sont rangées par couleur !",
            "🧽 %s est astiqué ! Les lutins n'ont plus d'excuse pour glisser sur les miettes de cookies."
    );

    private static final List<String> SOOTHE_QUOTES = List.of(
            "🐺🍪 Le Père Noël distribue des sablés à la cannelle aux loups-garous : la meute ronronne comme des chatons !",
            "🐺🎶 « Qui sont les bons gros toutous du Pôle Nord ? » La colonie remue la queue et oublie de mordre les lutins !",
            "🐺🧣 Distribution de bonnets de Noël et de lait chaud : les loups-garous sont apaisés pour ce tour !"
    );

    private static final List<String> EULOGIES = List.of(
            "🕯️ %s a succombé au surmenage hivernal... On lui dédie une chanson de Noël.",
            "🫠 %s a tiré sa révérence polaire. Que son nom reste gravé sur une bûche glacée !",
            "❄️ %s a rejoint les étoiles du Pôle Nord (ou s'est transformé en flaque). Paix à son âme."
    );

    private ChristmasHumor() {
    }

    /**
     * Retourne une blague de Noël aléatoire.
     *
     * @param r générateur aléatoire
     * @return une blague en français
     */
    public static String randomJoke(Random r) {
        return JOKES.get(r.nextInt(JOKES.size()));
    }

    /**
     * Retourne une réplique humoristique lors d'un boost de magie.
     *
     * @param name nom du personnage boosté
     * @param r    générateur aléatoire
     * @return la réplique formatée
     */
    public static String randomBoostQuote(String name, Random r) {
        String template = BOOST_QUOTES.get(r.nextInt(BOOST_QUOTES.size()));
        return String.format(template, name != null ? name : "l'ami");
    }

    /**
     * Retourne une phrase humoristique lors du nettoyage d'un bâtiment.
     *
     * @param buildingName nom du bâtiment nettoyé
     * @param r            générateur aléatoire
     * @return la phrase formatée
     */
    public static String randomCleanQuote(String buildingName, Random r) {
        String template = CLEAN_QUOTES.get(r.nextInt(CLEAN_QUOTES.size()));
        return String.format(template, buildingName != null ? buildingName : "le bâtiment");
    }

    /**
     * Retourne une phrase humoristique lorsque la meute de lycanthropes est apaisée.
     *
     * @param r générateur aléatoire
     * @return la phrase formatée
     */
    public static String randomSoothePackQuote(Random r) {
        return SOOTHE_QUOTES.get(r.nextInt(SOOTHE_QUOTES.size()));
    }

    /**
     * Retourne une éloge funèbre comique lorsqu'un personnage disparaît.
     *
     * @param name nom du personnage
     * @param r    générateur aléatoire
     * @return la phrase formatée
     */
    public static String randomEulogy(String name, Random r) {
        String template = EULOGIES.get(r.nextInt(EULOGIES.size()));
        return String.format(template, name != null ? name : "un inconnu");
    }

    /**
     * Génère la bannière de victoire annonçant le décollage de la tournée du Père Noël.
     *
     * @param totalMagic  magie totale finale
     * @param ticks       nombre de tours écoulés
     * @param villageTime heure affichée par la Tour de l'Horloge
     * @return la bannière formatée
     */
    public static String victoryBanner(int totalMagic, int ticks, String villageTime) {
        return """
                
                ╔══════════════════════════════════════════════════════════════════════╗
                ║  🎅🛷 HO HO HO ! VICTOIRE ! LA TOURNÉE DU PÈRE NOËL DÉCOLLE ! 🎄✨   ║
                ╠══════════════════════════════════════════════════════════════════════╣
                ║  Les rennes ont mis le turbo, les lutins applaudissent et même les   ║
                ║  loups-garous hurlent « Vive Noël ! » au clair de lune !             ║
                ║  ⏰ Heure de l'Horloge : %-10s | 🌀 Tours : %-4d | ✨ Magie : %-5d ║
                ╚══════════════════════════════════════════════════════════════════════╝
                """.formatted(villageTime, ticks, totalMagic);
    }

    /**
     * Génère la bannière de défaite lorsque la magie du village s'effondre.
     *
     * @param totalMagic  magie totale finale
     * @param ticks       nombre de tours écoulés
     * @param villageTime heure affichée par la Tour de l'Horloge
     * @return la bannière formatée
     */
    public static String defeatBanner(int totalMagic, int ticks, String villageTime) {
        return """
                
                ╔══════════════════════════════════════════════════════════════════════╗
                ║  💔❄️ DÉFAITE ! LA MAGIE DE NOËL S'EST ÉTEINTE...                    ║
                ╠══════════════════════════════════════════════════════════════════════╣
                ║  Noël est reporté au 25 juillet. Les lutins ont réservé des billets  ║
                ║  pour Hawaï et le traîneau est en panne sèche de paillettes !        ║
                ║  ⏰ Heure de l'Horloge : %-10s | 🌀 Tours : %-4d | ✨ Magie : %-5d ║
                ╚══════════════════════════════════════════════════════════════════════╝
                """.formatted(villageTime, ticks, totalMagic);
    }
}
