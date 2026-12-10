package Village.Building.Exceptions;

import Village.Exceptions.VillageException;

/**
 * Exception levée lorsqu'une opération de maintenance échoue, est inutile,
 * ou lorsqu'un bâtiment nécessite un entretien avant de poursuivre ses activités.
 */
public class MaintenanceException extends VillageException {
    private static final long serialVersionUID = 1L;
    /**
     * Construit l'exception avec la raison de l'échec ou du besoin de maintenance.
     *
     * @param reason la description du problème de maintenance
     */
    public MaintenanceException(String reason) {
        super(reason);
    }
}
