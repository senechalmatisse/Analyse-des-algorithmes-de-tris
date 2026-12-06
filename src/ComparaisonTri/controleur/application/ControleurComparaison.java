package ComparaisonTri.controleur.application;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.Mesure;
import ComparaisonTri.modele.application.ModeleApplication;
import ComparaisonTri.modele.application.ModeleComparaison;
import ComparaisonTri.modele.application.ParametresTableau;
import ComparaisonTri.modele.application.ResultatsComparaison;
import ComparaisonTri.modele.application.ServiceComparaison;
import ComparaisonTri.routeur.Destination;
import ComparaisonTri.routeur.Route;
import ComparaisonTri.routeur.Routeur;
import ComparaisonTri.vue.application.EcranComparaison;
import ComparaisonTri.vue.application.Formats;

/**
 * Controleur de l'ecran "Comparer".
 */
public final class ControleurComparaison implements EcranComparaison.Actions, Destination {

    /** Taille des tableaux utilises pour "voir en action" depuis une comparaison. */
    static final int TAILLE_ANIMATION = 150;

    private final ModeleComparaison modele;
    private final ModeleApplication application;
    private final EcranComparaison vue;
    private final Routeur routeur;
    private final ServiceComparaison service = new ServiceComparaison();
    private TacheDeFond<ResultatsComparaison> tache;
    private String aMettreEnAvant;

    /**
     * @param modele      le modele de l'ecran.
     * @param application l'etat global (dossier du projet).
     * @param vue         la vue.
     * @param routeur     le routeur.
     */
    public ControleurComparaison(ModeleComparaison modele, ModeleApplication application, EcranComparaison vue,
                                 Routeur routeur) {
        this.modele = modele;
        this.application = application;
        this.vue = vue;
        this.routeur = routeur;
        vue.setActions(this);
        ControleurParametres.lier(vue.getPanneauParametres());
    }

    @Override
    public JComponent getVue() {
        return vue;
    }

    @Override
    public void activer(Object contexte) {
        if (contexte instanceof ParametresTableau) {
            vue.getPanneauParametres().ecrire((ParametresTableau) contexte);
        } else if (contexte instanceof String) {
            aMettreEnAvant = (String) contexte;
            vue.selectionnerAlgorithme(modele.getResultats() == null ? null : aMettreEnAvant);
        }
    }

    @Override
    public void lancer() {
        final ParametresTableau p;
        try {
            p = vue.getPanneauParametres().lire();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(vue, e.getMessage(), "Donn\u00e9es invalides", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final int nombre = vue.getNombreTableaux();
        final boolean lents = vue.isTrisLents();
        if (lents && p.getTaille() > 50_000) {
            int r = JOptionPane.showConfirmDialog(vue, "Avec " + Formats.entier(p.getTaille()) + " \u00e9l\u00e9ments, les tris "
                    + "lents (bulles, s\u00e9lection, insertion\u2026) peuvent prendre de longues minutes chacun.\nLancer quand m\u00eame ?",
                    "Calcul tr\u00e8s long", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
        }
        tache = new TacheDeFond<ResultatsComparaison>(modele, "Pr\u00e9paration\u2026") {
            @Override
            protected ResultatsComparaison calculer() {
                return service.comparer(p, nombre, lents, this);
            }

            @Override
            protected void reussite(ResultatsComparaison r) {
                modele.setResultats(r);
                modele.setEtat(EtatTache.TERMINE, "Comparaison termin\u00e9e en " + Formats.duree(r.getDureeSecondes()) + ".");
                if (aMettreEnAvant != null) {
                    vue.selectionnerAlgorithme(aMettreEnAvant);
                    aMettreEnAvant = null;
                }
            }
        };
        tache.lancer();
    }

    @Override
    public void annuler() {
        if (tache != null) {
            tache.annuler();
        }
    }

    @Override
    public void choisirMesure(Mesure mesure) {
        modele.setMesure(mesure);
    }

    @Override
    public void exporter() {
        ResultatsComparaison r = modele.getResultats();
        if (r == null) {
            return;
        }
        ParametresTableau p = r.getParametres();
        JFileChooser choix = new JFileChooser(dossierParDefaut());
        choix.setDialogTitle("Enregistrer les mesures");
        choix.setFileFilter(new FileNameExtensionFilter("Fichier CSV (tableur)", "csv"));
        choix.setSelectedFile(new File(String.format(Locale.ROOT, "comparaison_%d_elements_%d_pourcent_%s_%s.csv",
                p.getTaille(), p.getQuantite(), p.getForme().getCode(), p.getRepartition().getCode())));
        if (choix.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = choix.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) {
            f = new File(f.getParentFile(), f.getName() + ".csv");
        }
        if (f.exists() && JOptionPane.showConfirmDialog(vue, "Le fichier " + f.getName() + " existe d\u00e9j\u00e0. Le remplacer ?",
                "Fichier existant", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            r.exporterCSV(f);
            JOptionPane.showMessageDialog(vue, "Les mesures sont enregistr\u00e9es dans :\n" + f.getAbsolutePath()
                    + "\n\nCe fichier s'ouvre avec un tableur, ou dans l'\u00e9cran R\u00e9sultats.", "Mesures enregistr\u00e9es",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(vue, "Impossible d'\u00e9crire le fichier : " + e.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private File dossierParDefaut() {
        File d = application.getChemins().mesExperiences();
        if (!d.isDirectory() && !d.mkdirs()) {
            return new File(System.getProperty("user.home"));
        }
        return d;
    }

    @Override
    public void voirEnAction(String algorithme) {
        if (algorithme == null) {
            return;
        }
        ParametresTableau p = modele.getResultats() != null ? modele.getResultats().getParametres() : null;
        routeur.aller(Route.VISUALISER, new DemandeVisualisation(algorithme, p == null ? null
                : p.avecTaille(Math.min(p.getTaille(), tailleAnimation(p.getQuantite())))));
    }

    /**
     * Taille du tableau anime : petite, mais avec au moins quelques elements desordonnes.
     *
     * @param quantite quantite de desordre en pourcentage.
     * @return le nombre d'elements.
     */
    static int tailleAnimation(int quantite) {
        if (quantite == 0) {
            return TAILLE_ANIMATION;
        }
        return Math.min(2000, Math.max(TAILLE_ANIMATION, (int) Math.ceil(400.0 / quantite)));
    }

    /** @return vrai si une comparaison est en cours. */
    public boolean estOccupe() {
        return modele.getEtat().estEnCours();
    }

    /** Arrete la comparaison en cours (fermeture de l'application). */
    public void arreter() {
        annuler();
    }
}
