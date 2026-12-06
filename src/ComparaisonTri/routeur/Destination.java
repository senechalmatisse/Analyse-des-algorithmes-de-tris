package ComparaisonTri.routeur;

import javax.swing.JComponent;

/**
 * Ecran accessible par le routeur : sa vue, et le controleur qui la prepare a l'arrivee.
 */
public interface Destination {

    /** @return la vue de l'ecran. */
    JComponent getVue();

    /**
     * Appele quand l'utilisateur arrive sur l'ecran.
     *
     * @param contexte donnees transmises par l'ecran precedent (ou null).
     */
    void activer(Object contexte);
}
