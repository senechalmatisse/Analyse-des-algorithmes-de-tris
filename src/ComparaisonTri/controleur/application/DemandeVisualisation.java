package ComparaisonTri.controleur.application;

import ComparaisonTri.modele.application.ParametresTableau;

/**
 * Contexte de navigation vers l'ecran "Voir un tri" : l'algorithme a montrer et, si besoin,
 * les donnees a utiliser.
 */
public final class DemandeVisualisation {

    private final String algorithme;
    private final ParametresTableau parametres;

    /**
     * @param algorithme identifiant de l'algorithme.
     * @param parametres les donnees (ou null pour garder celles de l'ecran).
     */
    public DemandeVisualisation(String algorithme, ParametresTableau parametres) {
        this.algorithme = algorithme;
        this.parametres = parametres;
    }

    /** @return l'identifiant de l'algorithme. */
    public String getAlgorithme() {
        return algorithme;
    }

    /** @return les donnees, ou null. */
    public ParametresTableau getParametres() {
        return parametres;
    }
}
