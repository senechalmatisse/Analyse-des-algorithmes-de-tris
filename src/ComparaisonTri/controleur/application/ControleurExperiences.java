package ComparaisonTri.controleur.application;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JOptionPane;

import ComparaisonTri.modele.application.ConfigurationExperience;
import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.ModeleApplication;
import ComparaisonTri.modele.application.ModeleExperience;
import ComparaisonTri.modele.application.ParametresTableau;
import ComparaisonTri.modele.application.PlanExperience;
import ComparaisonTri.modele.application.ServiceCampagne;
import ComparaisonTri.routeur.Destination;
import ComparaisonTri.routeur.Route;
import ComparaisonTri.routeur.Routeur;
import ComparaisonTri.vue.application.EcranExperiences;
import ComparaisonTri.vue.application.Formats;

/**
 * Controleur de l'ecran "Experimenter".
 */
public final class ControleurExperiences implements EcranExperiences.Actions, Destination {

    /** Au-dela de cette duree estimee, on demande confirmation. */
    private static final double DUREE_CONFIRMATION = 10 * 60;

    private final ModeleExperience modele;
    private final ModeleApplication application;
    private final EcranExperiences vue;
    private final Routeur routeur;
    private final OuvreurDocuments ouvreur;
    private TacheDeFond<File> tache;

    /**
     * @param modele      le modele de l'ecran.
     * @param application l'etat global (dossier du projet).
     * @param vue         la vue.
     * @param routeur     le routeur.
     * @param ouvreur     l'ouvreur de documents.
     */
    public ControleurExperiences(ModeleExperience modele, ModeleApplication application, EcranExperiences vue,
                                 Routeur routeur, OuvreurDocuments ouvreur) {
        this.modele = modele;
        this.application = application;
        this.vue = vue;
        this.routeur = routeur;
        this.ouvreur = ouvreur;
        vue.setActions(this);
        ControleurParametres.lier(vue.getPanneauParametres());
    }

    @Override
    public JComponent getVue() {
        return vue;
    }

    @Override
    public void activer(Object contexte) {
        // rien a preparer
    }

    @Override
    public void lancer() {
        final PlanExperience plan = vue.getPlan();
        final int graines = vue.getGraines();
        ParametresTableau p = null;
        if (plan.estPersonnalise()) {
            try {
                p = vue.getPanneauParametres().lire();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(vue, e.getMessage(), "Donn\u00e9es invalides", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        double duree = plan.dureeEstimee(graines, p == null ? 0 : p.getTaille());
        if (duree > DUREE_CONFIRMATION && JOptionPane.showConfirmDialog(vue, "Cette exp\u00e9rience devrait durer "
                + Formats.dureeApprox(duree) + ".\nVous pourrez l'arr\u00eater \u00e0 tout moment (les mesures d\u00e9j\u00e0 faites sont "
                + "conserv\u00e9es).\n\nLancer l'exp\u00e9rience ?", "Exp\u00e9rience longue", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        final List<ConfigurationExperience> configurations = ServiceCampagne.construirePlan(plan, p);
        final File fichier = nouveauFichier(plan);
        modele.setFichier(null);
        modele.journaliser("\u2014 " + plan.getTitre() + " : " + configurations.size() + " configurations \u00d7 " + graines
                + " tableau(x), fichier " + fichier.getName());
        tache = new TacheDeFond<File>(modele, "Pr\u00e9paration\u2026") {
            private String dernier = "";

            @Override
            protected File calculer() throws Exception {
                new ServiceCampagne().executer(plan.getCode(), configurations, fichier, graines, this);
                return fichier;
            }

            @Override
            protected void etape(int fait, int total, String message) {
                int i = message.indexOf(" \u2014 ");
                String tableau = i < 0 ? message : message.substring(i + 3);
                if (i >= 0 && !tableau.equals(dernier)) {
                    dernier = tableau;
                    modele.journaliser(tableau);
                }
            }

            @Override
            protected void reussite(File f) {
                modele.setFichier(f);
                modele.setEtat(EtatTache.TERMINE, "Exp\u00e9rience termin\u00e9e en " + Formats.duree(modele.getSecondesEcoulees())
                        + ". Cliquez sur \u00ab Voir les courbes \u00bb pour explorer les mesures.");
                modele.journaliser("Termin\u00e9 : " + f.getAbsolutePath());
            }

            @Override
            protected void annulation() {
                modele.setFichier(fichier);
                modele.setEtat(EtatTache.ANNULE, "Exp\u00e9rience arr\u00eat\u00e9e : les mesures d\u00e9j\u00e0 faites sont conserv\u00e9es.");
                modele.journaliser("Arr\u00eat\u00e9 par l'utilisateur.");
            }

            @Override
            protected void echec(Throwable erreur) {
                modele.journaliser("Erreur : " + erreur);
            }
        };
        tache.lancer();
    }

    private File nouveauFichier(PlanExperience plan) {
        File dossier = application.getChemins().mesExperiences();
        String base = plan.getCode() + "_" + new SimpleDateFormat("yyyy-MM-dd_HH'h'mm").format(new Date());
        File f = new File(dossier, base + ".csv");
        for (int k = 2; f.exists(); k++) {
            f = new File(dossier, base + "_" + k + ".csv");
        }
        return f;
    }

    @Override
    public void annuler() {
        if (tache != null) {
            tache.annuler();
        }
    }

    @Override
    public void voirResultats() {
        if (modele.getFichier() != null) {
            routeur.aller(Route.RESULTATS, modele.getFichier());
        }
    }

    @Override
    public void ouvrirDossier() {
        File d = application.getChemins().mesExperiences();
        d.mkdirs();
        ouvreur.ouvrir(d);
    }

    /** @return vrai si une experience est en cours. */
    public boolean estOccupe() {
        return modele.getEtat().estEnCours();
    }

    /** Arrete l'experience en cours (fermeture de l'application). */
    public void arreter() {
        annuler();
    }
}
