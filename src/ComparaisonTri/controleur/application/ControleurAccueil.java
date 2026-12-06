package ComparaisonTri.controleur.application;

import java.io.File;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import ComparaisonTri.modele.application.CheminsProjet;
import ComparaisonTri.modele.application.ModeleApplication;
import ComparaisonTri.routeur.Destination;
import ComparaisonTri.routeur.Routeur;
import ComparaisonTri.vue.application.EcranAccueil;

/**
 * Controleur de l'ecran d'accueil : navigation, documents et choix du dossier du projet.
 */
public final class ControleurAccueil implements Destination {

    private final ModeleApplication application;
    private final EcranAccueil vue;
    private final OuvreurDocuments ouvreur;

    /**
     * @param application l'etat global (dossier du projet).
     * @param vue         la vue.
     * @param routeur     le routeur.
     * @param ouvreur     l'ouvreur de documents.
     */
    public ControleurAccueil(ModeleApplication application, EcranAccueil vue, Routeur routeur, OuvreurDocuments ouvreur) {
        this.application = application;
        this.vue = vue;
        this.ouvreur = ouvreur;
        vue.surOuverture(routeur::aller);
        vue.surDocument(this::ouvrir);
        vue.surChoixDossier(e -> choisirDossier());
        application.ajouterEcouteur(e -> vue.setAvertissementDossier(!application.getChemins().estTrouve()));
        vue.setAvertissementDossier(!application.getChemins().estTrouve());
    }

    @Override
    public JComponent getVue() {
        return vue;
    }

    @Override
    public void activer(Object contexte) {
        // rien a preparer
    }

    /**
     * Ouvre un document du projet.
     *
     * @param document le document.
     */
    public void ouvrir(EcranAccueil.Document document) {
        CheminsProjet c = application.getChemins();
        switch (document) {
            case RAPPORT:
                ouvreur.ouvrir(c.rapportPDF());
                break;
            case README:
                ouvreur.ouvrir(c.readme());
                break;
            case JAVADOC:
                ouvreur.ouvrir(c.javadoc());
                break;
            default:
                ouvreur.ouvrir(c.resultats());
                break;
        }
    }

    /** Demande a l'utilisateur ou se trouve le dossier du projet. */
    public void choisirDossier() {
        JFileChooser choix = new JFileChooser(application.getChemins().getRacine());
        choix.setDialogTitle("Dossier du projet (celui qui contient \u00ab resultats \u00bb et \u00ab rapport \u00bb)");
        choix.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (choix.showOpenDialog(vue) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File dossier = choix.getSelectedFile();
        CheminsProjet c = CheminsProjet.depuis(dossier);
        if (c == null) {
            JOptionPane.showMessageDialog(vue, "Ce dossier ne contient pas le projet (ni \u00ab resultats \u00bb, ni \u00ab src \u00bb et "
                    + "\u00ab rapport \u00bb).", "Dossier non reconnu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        application.setChemins(c);
    }
}
