package ComparaisonTri.modele.application;

/**
 * Suivi d'une tache longue : avancement et demande d'annulation.
 * <p>Les services du modele l'appellent regulierement ; le controleur qui les lance le relaie a
 * l'interface (barre de progression) et transmet la demande d'annulation de l'utilisateur.</p>
 */
public interface Suivi {

    /** Suivi qui ignore l'avancement et n'annule jamais. */
    Suivi AUCUN = new Suivi() {
        @Override
        public void avancer(int fait, int total, String message) {
            // rien
        }

        @Override
        public boolean estAnnule() {
            return false;
        }
    };

    /**
     * Signale l'avancement.
     *
     * @param fait    nombre d'etapes realisees.
     * @param total   nombre total d'etapes.
     * @param message description de l'etape en cours.
     */
    void avancer(int fait, int total, String message);

    /** @return vrai si l'utilisateur a demande l'annulation. */
    boolean estAnnule();

    /**
     * Leve {@link TacheAnnulee} si l'annulation a ete demandee.
     */
    default void verifierAnnulation() {
        if (estAnnule()) {
            throw new TacheAnnulee();
        }
    }
}
