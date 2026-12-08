package Village.Character.Capacities;

import Village.Character.Exceptions.CharacterRestingException;

public interface Worker {

    void work() throws CharacterRestingException;
    void stopWorking();
    boolean isWorking();
}
