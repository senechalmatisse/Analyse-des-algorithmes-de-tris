package ComparaisonTri.controleur.application;

import ComparaisonTri.vue.application.PanneauParametres;

/**
 * Controleur du formulaire de choix des donnees : met a jour l'apercu du tableau a chaque
 * modification.
 */
public final class ControleurParametres {

    private ControleurParametres() {
    }

    /**
     * Branche le controleur sur un formulaire.
     *
     * @param panneau le formulaire.
     */
    public static void lier(final PanneauParametres panneau) {
        Runnable apercu = () -> panneau.afficherApercu(panneau.lireApercu().generateur(0).getTableau());
        panneau.surModification(apercu);
        apercu.run();
    }
}
