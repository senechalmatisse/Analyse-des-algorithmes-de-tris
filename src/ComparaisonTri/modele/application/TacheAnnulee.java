package ComparaisonTri.modele.application;

/**
 * Levee par un service lorsque l'utilisateur a demande l'annulation de la tache.
 */
public class TacheAnnulee extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Cree l'exception. */
    public TacheAnnulee() {
        super("Tache annulee par l'utilisateur");
    }
}
