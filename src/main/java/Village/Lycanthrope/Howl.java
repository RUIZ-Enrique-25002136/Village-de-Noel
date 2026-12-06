package Village.Lycanthrope;

import Village.Character.Types.Lycanthrope;

public class Howl {
    private final Lycanthrope emitter;
    private final HowlType type;
    private final Pack pack;
    private final boolean response;

    public Howl(Lycanthrope emitter, HowlType type, boolean response) {
        this.emitter = emitter;
        this.type = type;
        this.pack = emitter != null ? emitter.getPack() : null;
        this.response = response;
    }

    public Lycanthrope getEmitter() {
        return emitter;
    }

    public HowlType getType() {
        return type;
    }

    public Pack getPack() {
        return pack;
    }

    public boolean isResponse() {
        return response;
    }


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
