package Village.exceptions;

public class BuildingFullException extends VillageException {
    public BuildingFullException(String buildingName) {
        super("Building " + buildingName + " is full");
    }
}
