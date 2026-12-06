package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import ComparaisonTri.routeur.Route;

/**
 * Ecran d'accueil : presentation du projet, acces a chaque fonction et aux documents.
 */
public final class EcranAccueil extends Ecran {

    private static final long serialVersionUID = 1L;
    private static final int LARGEUR_TUILE = 230;

    /** Documents proposes sur l'accueil. */
    public enum Document {
        /** Le rapport du projet (PDF). */ RAPPORT,
        /** Le fichier README. */ README,
        /** La documentation technique (Javadoc). */ JAVADOC,
        /** Le dossier des resultats. */ RESULTATS
    }

    private final JPanel avertissement = Theme.transparent(new BorderLayout(12, 0));
    private final Bouton choisirDossier = new Bouton("Choisir le dossier du projet\u2026", Bouton.Style.SECONDAIRE);
    private Consumer<Route> ecouteurRoutes = r -> { };
    private Consumer<Document> ecouteurDocuments = d -> { };

    /** Construit l'ecran. */
    public EcranAccueil() {
        super("Analyse des algorithmes de tri",
                "Comment l'efficacit\u00e9 d'un algorithme de tri d\u00e9pend-elle du d\u00e9sordre des donn\u00e9es ?");

        JPanel colonne = Theme.transparent(null);
        colonne.setLayout(new BoxLayout(colonne, BoxLayout.Y_AXIS));

        avertissement.setVisible(false);
        colonne.add(avertissement);

        colonne.add(Theme.paragraphe("Ce logiciel accompagne le projet \u00ab Analyse des algorithmes de tris \u00bb "
                + "(Universit\u00e9 de Caen Normandie). Il fabrique des tableaux plus ou moins d\u00e9sordonn\u00e9s \u2014 vous choisissez "
                + "la **quantit\u00e9** de d\u00e9sordre et sa **r\u00e9partition** \u2014 puis mesure pour **20 algorithmes de tri** le "
                + "nombre de comparaisons, le nombre d'acc\u00e8s aux donn\u00e9es et le temps d'ex\u00e9cution. Tout se fait depuis "
                + "ces \u00e9crans, sans ligne de commande.", 820, Theme.ENCRE));
        colonne.add(Box.createVerticalStrut(18));

        colonne.add(Theme.sousTitre("Par o\u00f9 commencer ?"));
        colonne.add(Box.createVerticalStrut(10));
        JPanel etapes = Theme.transparent(new GridLayout(1, 3, 14, 0));
        etapes.add(tuile(Route.VISUALISER, "1. Comprendre",
                "Regardez un tri travailler sur un petit tableau, ou deux tris en duel sur le m\u00eame tableau.", "Voir un tri"));
        etapes.add(tuile(Route.COMPARER, "2. Comparer",
                "Choisissez un type de donn\u00e9es et classez les 20 algorithmes en quelques secondes.", "Comparer"));
        etapes.add(tuile(Route.EXPERIMENTER, "3. Exp\u00e9rimenter",
                "Faites varier le d\u00e9sordre de 0 \u00e0 100 % et observez les courbes d'efficacit\u00e9.", "Exp\u00e9rimenter"));
        colonne.add(etapes);
        colonne.add(Box.createVerticalStrut(18));

        colonne.add(Theme.sousTitre("Aller plus loin"));
        colonne.add(Box.createVerticalStrut(10));
        JPanel autres = Theme.transparent(new GridLayout(1, 3, 14, 0));
        autres.add(tuile(Route.RESULTATS, "R\u00e9sultats",
                "Les courbes interactives et les figures de la campagne de mesures du rapport.", "Voir les r\u00e9sultats"));
        autres.add(tuile(Route.ALGORITHMES, "Les 20 algorithmes",
                "Principe, complexit\u00e9, stabilit\u00e9 et m\u00e9moire utilis\u00e9e par chaque algorithme.", "Consulter"));
        autres.add(tuile(Route.VERIFIER, "V\u00e9rifier le programme",
                "Lancez les tests automatiques : chaque algorithme trie-t-il correctement ?", "V\u00e9rifier"));
        colonne.add(autres);
        colonne.add(Box.createVerticalStrut(18));

        colonne.add(Theme.sousTitre("Documents du projet"));
        colonne.add(Box.createVerticalStrut(8));
        JPanel documents = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        documents.add(document("Rapport (PDF)", Icones.Nom.DOCUMENT, Document.RAPPORT));
        documents.add(Box.createHorizontalStrut(10));
        documents.add(document("Lisez-moi (README)", Icones.Nom.DOCUMENT, Document.README));
        documents.add(Box.createHorizontalStrut(10));
        documents.add(document("Documentation technique", Icones.Nom.AIDE, Document.JAVADOC));
        documents.add(Box.createHorizontalStrut(10));
        documents.add(document("Dossier des r\u00e9sultats", Icones.Nom.DOSSIER, Document.RESULTATS));
        colonne.add(documents);

        JPanel haut = Theme.transparent(new BorderLayout());
        haut.add(colonne, BorderLayout.NORTH);
        setContenu(defilement(haut));
    }

    private Tuile tuile(final Route route, String titre, String description, String invitation) {
        Tuile t = new Tuile(Icones.icone(BarreLaterale.nomIcone(route), 22, Theme.ACCENT_FONCE), titre, description,
                invitation, LARGEUR_TUILE);
        t.addActionListener(e -> ecouteurRoutes.accept(route));
        return t;
    }

    private Bouton document(String libelle, Icones.Nom icone, final Document document) {
        Bouton b = new Bouton(libelle, Icones.icone(icone, 16, Theme.ENCRE), Bouton.Style.SECONDAIRE);
        b.addActionListener(e -> ecouteurDocuments.accept(document));
        return b;
    }

    /** @param ecouteur appele quand l'utilisateur ouvre un ecran depuis l'accueil. */
    public void surOuverture(Consumer<Route> ecouteur) {
        this.ecouteurRoutes = ecouteur;
    }

    /** @param ecouteur appele quand l'utilisateur ouvre un document. */
    public void surDocument(Consumer<Document> ecouteur) {
        this.ecouteurDocuments = ecouteur;
    }

    /** @param ecouteur appele quand l'utilisateur veut indiquer le dossier du projet. */
    public void surChoixDossier(ActionListener ecouteur) {
        choisirDossier.addActionListener(ecouteur);
    }

    /**
     * Affiche (ou masque) l'avertissement "dossier du projet introuvable".
     *
     * @param visible vrai pour l'afficher.
     */
    public void setAvertissementDossier(boolean visible) {
        avertissement.removeAll();
        if (visible) {
            JPanel encadre = Theme.encadre("Le dossier du projet n'a pas \u00e9t\u00e9 trouv\u00e9 : la comparaison, la visualisation et "
                    + "les tests fonctionnent, mais le rapport et les mesures du rapport ne sont pas accessibles. "
                    + "Indiquez le dossier qui contient \u00ab resultats \u00bb et \u00ab rapport \u00bb.", 600, Theme.AVERTISSEMENT_PALE,
                    Theme.AVERTISSEMENT);
            encadre.add(choisirDossier, BorderLayout.EAST);
            avertissement.add(encadre, BorderLayout.CENTER);
            avertissement.setBorder(Theme.marges(0, 0, 16, 0));
        }
        avertissement.setVisible(visible);
        revalidate();
    }
}
