package ComparaisonTri.controleur.application;

import javax.swing.JComponent;

import ComparaisonTri.routeur.Destination;
import ComparaisonTri.routeur.Route;
import ComparaisonTri.routeur.Routeur;
import ComparaisonTri.vue.application.EcranAlgorithmes;

/**
 * Controleur de l'ecran "Algorithmes" : passerelles vers la visualisation et la comparaison.
 */
public final class ControleurAlgorithmes implements Destination {

    private final EcranAlgorithmes vue;

    /**
     * @param vue     la vue.
     * @param routeur le routeur.
     */
    public ControleurAlgorithmes(EcranAlgorithmes vue, final Routeur routeur) {
        this.vue = vue;
        vue.surVoir(a -> routeur.aller(Route.VISUALISER, new DemandeVisualisation(a, null)));
        vue.surComparer(a -> routeur.aller(Route.COMPARER, a));
    }

    @Override
    public JComponent getVue() {
        return vue;
    }

    @Override
    public void activer(Object contexte) {
        if (contexte instanceof String) {
            vue.montrer((String) contexte);
        }
    }
}
