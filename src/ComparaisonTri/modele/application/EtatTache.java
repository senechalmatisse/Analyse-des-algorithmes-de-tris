package ComparaisonTri.modele.application;

/**
 * Etat d'une tache longue (comparaison, experience, tests...).
 */
public enum EtatTache {
    /** Aucune tache en cours ; rien n'a encore ete lance. */
    PRET,
    /** Tache en cours d'execution. */
    EN_COURS,
    /** Tache terminee avec succes. */
    TERMINE,
    /** Tache interrompue par l'utilisateur. */
    ANNULE,
    /** Tache terminee sur une erreur. */
    ERREUR;

    /** @return vrai si une tache est en cours. */
    public boolean estEnCours() {
        return this == EN_COURS;
    }
}
