package ComparaisonTri.controleur.application;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JOptionPane;
import javax.swing.KeyStroke;

import ComparaisonTri.modele.application.CheminsProjet;
import ComparaisonTri.modele.application.ModeleApplication;
import ComparaisonTri.modele.application.ModeleComparaison;
import ComparaisonTri.modele.application.ModeleExperience;
import ComparaisonTri.modele.application.ModeleResultats;
import ComparaisonTri.modele.application.ModeleTache;
import ComparaisonTri.modele.application.ModeleTests;
import ComparaisonTri.modele.application.ModeleVisualisation;
import ComparaisonTri.routeur.Route;
import ComparaisonTri.routeur.Routeur;
import ComparaisonTri.vue.application.EcranAccueil;
import ComparaisonTri.vue.application.EcranAlgorithmes;
import ComparaisonTri.vue.application.EcranComparaison;
import ComparaisonTri.vue.application.EcranExperiences;
import ComparaisonTri.vue.application.EcranResultats;
import ComparaisonTri.vue.application.EcranTests;
import ComparaisonTri.vue.application.EcranVisualisation;
import ComparaisonTri.vue.application.FenetreApplication;
import ComparaisonTri.vue.application.GuideDemarrage;
import ComparaisonTri.vue.application.Icones;

/**
 * Assemble l'application : cree les modeles, les vues et les controleurs, enregistre les ecrans
 * aupres du routeur et gere les menus et la fermeture.
 */
public final class ControleurApplication {

    private final FenetreApplication fenetre;
    private final Routeur routeur;
    private final OuvreurDocuments ouvreur;
    private final ControleurAccueil accueil;
    private final ControleurComparaison comparaison;
    private final ControleurVisualisation visualisation;
    private final ControleurExperiences experiences;
    private final ControleurResultats resultats;
    private final ControleurTests tests;

    /** @param chemins les chemins du projet detectes au demarrage. */
    public ControleurApplication(CheminsProjet chemins) {
        ModeleApplication application = new ModeleApplication(chemins);
        fenetre = new FenetreApplication(this::naviguer);
        routeur = new Routeur(fenetre);
        ouvreur = new OuvreurDocuments(fenetre);

        ModeleComparaison modeleComparaison = new ModeleComparaison();
        ModeleVisualisation modeleVisualisation = new ModeleVisualisation();
        ModeleExperience modeleExperience = new ModeleExperience();
        ModeleResultats modeleResultats = new ModeleResultats();
        ModeleTests modeleTests = new ModeleTests();

        accueil = new ControleurAccueil(application, new EcranAccueil(), routeur, ouvreur);
        comparaison = new ControleurComparaison(modeleComparaison, application, new EcranComparaison(modeleComparaison),
                routeur);
        visualisation = new ControleurVisualisation(modeleVisualisation, new EcranVisualisation(modeleVisualisation));
        experiences = new ControleurExperiences(modeleExperience, application, new EcranExperiences(modeleExperience),
                routeur, ouvreur);
        resultats = new ControleurResultats(modeleResultats, application, new EcranResultats(modeleResultats), ouvreur);
        tests = new ControleurTests(modeleTests, new EcranTests(modeleTests));

        routeur.enregistrer(Route.ACCUEIL, accueil);
        routeur.enregistrer(Route.COMPARER, comparaison);
        routeur.enregistrer(Route.VISUALISER, visualisation);
        routeur.enregistrer(Route.EXPERIMENTER, experiences);
        routeur.enregistrer(Route.RESULTATS, resultats);
        routeur.enregistrer(Route.ALGORITHMES, new ControleurAlgorithmes(new EcranAlgorithmes(), routeur));
        routeur.enregistrer(Route.VERIFIER, tests);

        // la lecture s'arrete quand on quitte l'ecran d'animation ; la barre d'etat rappelle l'ecran courant
        routeur.surNavigation(r -> {
            if (r != Route.VISUALISER) {
                visualisation.pause();
            }
            fenetre.setStatut(r.getDescription());
        });
        application.ajouterEcouteur(e -> resultats.actualiserFichiers());

        // barre d'etat : messages des taches longues
        for (final ModeleTache m : new ModeleTache[]{modeleComparaison, modeleVisualisation, modeleExperience,
            modeleResultats, modeleTests}) {
            PropertyChangeListener l = e -> {
                if ("etat".equals(e.getPropertyName())) {
                    fenetre.setStatut(m.getMessage());
                }
            };
            m.ajouterEcouteur(l);
        }

        construireMenus();
        fenetre.getBarreLaterale().ajouterLien("Rapport (PDF)", Icones.Nom.DOCUMENT,
                e -> accueil.ouvrir(EcranAccueil.Document.RAPPORT));
        fenetre.getBarreLaterale().ajouterLien("Guide de d\u00e9marrage", Icones.Nom.AIDE, e -> guide());
        fenetre.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                quitter();
            }
        });
        routeur.aller(Route.ACCUEIL);
    }

    private void construireMenus() {
        boolean mac = System.getProperty("os.name", "").toLowerCase().contains("mac");
        int ctrl = mac ? InputEvent.META_DOWN_MASK : InputEvent.CTRL_DOWN_MASK;
        fenetre.ajouterMenu("Fichier", "Ouvrir un fichier de mesures\u2026", KeyStroke.getKeyStroke(KeyEvent.VK_O, ctrl), e -> {
            routeur.aller(Route.RESULTATS);
            resultats.ouvrirAutreFichier();
        });
        fenetre.ajouterMenu("Fichier", "Indiquer le dossier du projet\u2026", null, e -> accueil.choisirDossier());
        fenetre.ajouterMenu("Fichier", null, null, null);
        fenetre.ajouterMenu("Fichier", "Quitter", KeyStroke.getKeyStroke(KeyEvent.VK_Q, ctrl), e -> quitter());
        int numero = 1;
        for (final Route r : Route.values()) {
            fenetre.ajouterMenu("Aller \u00e0", r.getLibelle(), KeyStroke.getKeyStroke(KeyEvent.VK_0 + numero++, ctrl),
                    e -> routeur.aller(r));
        }
        fenetre.ajouterMenu("Aide", "Guide de d\u00e9marrage", KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), e -> guide());
        fenetre.ajouterMenu("Aide", "Rapport du projet (PDF)", null, e -> accueil.ouvrir(EcranAccueil.Document.RAPPORT));
        fenetre.ajouterMenu("Aide", "Lisez-moi (README)", null, e -> accueil.ouvrir(EcranAccueil.Document.README));
        fenetre.ajouterMenu("Aide", "Documentation technique (Javadoc)", null,
                e -> accueil.ouvrir(EcranAccueil.Document.JAVADOC));
        fenetre.ajouterMenu("Aide", null, null, null);
        fenetre.ajouterMenu("Aide", "\u00c0 propos", null, e -> JOptionPane.showMessageDialog(fenetre,
                "Analyse des algorithmes de tri\n\nProjet de l'Universit\u00e9 de Caen Normandie\n"
                        + "Christopher Bird, Quentin Rondeau, Matisse Senechal\n\n"
                        + "20 algorithmes de tri, un g\u00e9n\u00e9rateur de tableaux au d\u00e9sordre r\u00e9glable (quantit\u00e9, r\u00e9partition,\n"
                        + "forme) et des mesures d'efficacit\u00e9 : comparaisons, acc\u00e8s aux donn\u00e9es, temps d'ex\u00e9cution.\n\n"
                        + "Java " + System.getProperty("java.version"), "\u00c0 propos", JOptionPane.INFORMATION_MESSAGE));

    }

    private void naviguer(Route route) {
        routeur.aller(route);
    }

    private void guide() {
        ouvreur.afficherTexte("Guide de d\u00e9marrage", GuideDemarrage.texte());
    }

    /** Ferme l'application, apres confirmation si un calcul est en cours. */
    public void quitter() {
        boolean occupe = comparaison.estOccupe() || experiences.estOccupe() || resultats.estOccupe() || tests.estOccupe();
        if (occupe && JOptionPane.showConfirmDialog(fenetre, "Un calcul est en cours. Quitter quand m\u00eame ?\n"
                + "(Les mesures d'une exp\u00e9rience d\u00e9j\u00e0 enregistr\u00e9es sont conserv\u00e9es.)", "Quitter",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        comparaison.arreter();
        experiences.arreter();
        resultats.arreter();
        visualisation.arreter();
        fenetre.dispose();
        System.exit(0);
    }

    /** Affiche la fenetre. */
    public void afficher() {
        fenetre.setVisible(true);
    }

    /** @return la fenetre principale (pour les tests). */
    public FenetreApplication getFenetre() {
        return fenetre;
    }

    /** @return le routeur (pour les tests). */
    public Routeur getRouteur() {
        return routeur;
    }
}
