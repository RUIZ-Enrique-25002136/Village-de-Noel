package Village.exceptions;

public class UnauthorizedException extends VillageException {
    public UnauthorizedException(String reason) {
        super(reason);
    }
}
