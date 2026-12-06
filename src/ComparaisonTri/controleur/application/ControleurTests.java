package ComparaisonTri.controleur.application;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.ModeleTests;
import ComparaisonTri.modele.application.ServiceTests;
import ComparaisonTri.routeur.Destination;
import ComparaisonTri.vue.application.EcranTests;

/**
 * Controleur de l'ecran "Verifier" : execute les tests JUnit en arriere-plan.
 */
public final class ControleurTests implements Destination {

    private final ModeleTests modele;
    private final EcranTests vue;
    private TacheDeFond<Integer> tache;

    /**
     * @param modele le modele de l'ecran.
     * @param vue    la vue.
     */
    public ControleurTests(ModeleTests modele, EcranTests vue) {
        this.modele = modele;
        this.vue = vue;
        vue.surLancement(this::lancer);
        vue.surAnnulation(() -> {
            if (tache != null) {
                tache.annuler();
            }
        });
    }

    @Override
    public JComponent getVue() {
        return vue;
    }

    @Override
    public void activer(Object contexte) {
        // les tests ne se lancent qu'a la demande
    }

    /** Lance les tests. */
    public void lancer() {
        modele.effacer();
        tache = new TacheDeFond<Integer>(modele, "Lancement des tests\u2026") {
            @Override
            protected Integer calculer() {
                return new ServiceTests().executer(r -> SwingUtilities.invokeLater(() -> modele.ajouter(r)), this);
            }

            @Override
            protected void reussite(Integer echecs) {
                // les derniers resultats sont publies juste avant : on termine apres eux
                SwingUtilities.invokeLater(() -> modele.setEtat(EtatTache.TERMINE, echecs == 0
                        ? "Tous les tests sont r\u00e9ussis."
                        : echecs + " test(s) en \u00e9chec : voir le d\u00e9tail ci-dessous."));
            }
        };
        tache.lancer();
    }

    /** @return vrai si les tests sont en cours. */
    public boolean estOccupe() {
        return modele.getEtat().estEnCours();
    }
}
