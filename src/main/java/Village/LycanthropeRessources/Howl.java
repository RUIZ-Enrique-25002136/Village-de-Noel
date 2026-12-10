package Village.LycanthropeRessources;

import Village.Character.Types.Lycanthrope;
import Village.LycanthropeRessources.Attributes.HowlType;

/**
 * Représente un hurlement émis par un {@link Lycanthrope}, caractérisé par son type,
 * sa meute d'origine et le fait qu'il s'agisse d'un appel initial ou d'une réponse.
 */
public class Howl {
    private final Lycanthrope emitter;
    private final HowlType type;
    private final Pack pack;
    private final boolean response;

    /**
     * Construit un hurlement émis par un lycanthrope.
     *
     * @param emitter  le lycanthrope émetteur
     * @param type     le type de hurlement
     * @param response {@code true} s'il s'agit d'une réponse à un autre hurlement
     */
    public Howl(Lycanthrope emitter, HowlType type, boolean response) {
        this.emitter = emitter;
        this.type = type;
        this.pack = emitter != null ? emitter.getPack() : null;
        this.response = response;
    }

    /**
     * Retourne le lycanthrope ayant émis ce hurlement.
     *
     * @return le lycanthrope ayant émis ce hurlement
     */
    public Lycanthrope getEmitter() {
        return emitter;
    }

    /**
     * Retourne le type du hurlement.
     *
     * @return le type du hurlement
     */
    public HowlType getType() {
        return type;
    }

    /**
     * Retourne la meute de l'émetteur au moment de l'émission.
     *
     * @return la meute de l'émetteur, ou {@code null} s'il est solitaire
     */
    public Pack getPack() {
        return pack;
    }

    /**
     * Indique si ce hurlement est une réponse à un appel précédent.
     *
     * @return {@code true} si ce hurlement est une réponse
     */
    public boolean isResponse() {
        return response;
    }


    /** Affiche les caractéristiques du hurlement sur la sortie standard. */
    public void displayCharacteristics() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        String emitterName = emitter != null ? emitter.getName() : "unknown";
        String packName = pack != null ? pack.getName() : "loner";
        String kind = response ? "response" : "initial";
        return String.format("Howl [%s | %s] émitted by %s (pack : %s)",
                type.getLabel(), kind, emitterName, packName);
    }
}
