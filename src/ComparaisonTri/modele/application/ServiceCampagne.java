package ComparaisonTri.modele.application;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.donnees.BancDEssai;
import ComparaisonTri.modele.donnees.ResultatMesure;
import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.generateur.GenerateurDesordre;
import ComparaisonTri.modele.generateur.GenerateurImpl;
import ComparaisonTri.modele.generateur.MesuresDesordre;
import ComparaisonTri.modele.generateur.RepartitionDesordre;

/**
 * Campagnes de mesures : construit le plan d'experience puis mesure tous les algorithmes sur
 * chaque configuration et enregistre les resultats dans un fichier CSV.
 * <p>Utilise par l'application graphique et par le programme en ligne de commande
 * ({@code runExperimentation.sh}).</p>
 */
public final class ServiceCampagne {

    /** Au-dela de cette taille, les tris quadratiques ne sont pas mesures (experience "taille"). */
    public static final int TAILLE_MAX_QUADRATIQUE = 20_000;

    /** Nombre d'executions chronometrees pour les tris rapides (on garde la mediane). */
    public static final int REPETITIONS_CHRONO = 5;

    /** En-tete du fichier CSV produit. */
    public static final String ENTETE_CSV = "experience,taille,forme,repartition,desordre,graine,inversions,"
            + "tauxInversions,descentes,rem,exc,ham,deplacementMax,deplacementMoyen,algorithme,famille,stable,adaptatif,"
            + ResultatMesure.enteteCSV();

    private static final int[] QUANTITES = {0, 1, 2, 5, 10, 20, 30, 50, 75, 100};
    private static final int[] QUANTITES_REPARTITION = {5, 20, 50};
    private static final int[] TAILLES = {500, 1000, 2000, 5000, 10000, 20000, 50000, 100000, 200000};
    private static final int[] QUANTITES_TAILLE = {1, 10, 100};

    /**
     * Construit la liste des configurations d'un plan.
     *
     * @param plan       le plan.
     * @param parametres taille, forme, repartition et graine (plan personnalise seulement, sinon ignore).
     * @return les configurations.
     */
    public static List<ConfigurationExperience> construirePlan(PlanExperience plan, ParametresTableau parametres) {
        List<ConfigurationExperience> liste = new ArrayList<>();
        boolean complet = plan == PlanExperience.COMPLET;

        if (complet || plan == PlanExperience.QUANTITE) {
            for (FormeDesordre forme : FormeDesordre.values()) {
                for (int q : QUANTITES) {
                    liste.add(new ConfigurationExperience("quantite", 5000, forme, RepartitionDesordre.UNIFORME, q, 1));
                }
            }
        }
        if (complet || plan == PlanExperience.REPARTITION) {
            for (FormeDesordre forme : FormeDesordre.values()) {
                for (RepartitionDesordre repartition : RepartitionDesordre.values()) {
                    for (int q : QUANTITES_REPARTITION) {
                        liste.add(new ConfigurationExperience("repartition", 5000, forme, repartition, q, 1));
                    }
                }
            }
        }
        if (complet || plan == PlanExperience.TAILLE) {
            for (int q : QUANTITES_TAILLE) {
                for (int n : TAILLES) {
                    liste.add(new ConfigurationExperience("taille", n, FormeDesordre.MELANGE, RepartitionDesordre.UNIFORME,
                            q, 1));
                }
            }
        }
        if (plan == PlanExperience.RAPIDE) {
            for (FormeDesordre forme : FormeDesordre.values()) {
                for (int q : new int[]{0, 10, 100}) {
                    liste.add(new ConfigurationExperience("rapide", 500, forme, RepartitionDesordre.UNIFORME, q, 1));
                }
            }
        }
        if (plan == PlanExperience.PERSONNALISEE) {
            for (int q : QUANTITES) {
                liste.add(new ConfigurationExperience("personnalisee", parametres.getTaille(), parametres.getForme(),
                        parametres.getRepartition(), q, parametres.getGraine()));
            }
        }
        return liste;
    }

    /**
     * Indique si un algorithme est mesure pour une configuration (les tris quadratiques sont
     * ignores sur les grands tableaux, ou ils prendraient plusieurs minutes).
     *
     * @param tri l'algorithme.
     * @param c   la configuration.
     * @return vrai si l'algorithme est mesure.
     */
    public static boolean estMesure(Tri tri, ConfigurationExperience c) {
        return !(tri.getFiche().estQuadratique() && c.getTaille() > TAILLE_MAX_QUADRATIQUE);
    }

    /**
     * Execute une campagne.
     *
     * @param plan           le plan (pour le fichier d'informations).
     * @param configurations les configurations a mesurer.
     * @param sortie         le fichier CSV a ecrire.
     * @param nombreGraines  nombre de tableaux differents par configuration.
     * @param suivi          avancement et annulation.
     * @throws IOException  en cas d'erreur d'ecriture.
     * @throws TacheAnnulee si l'utilisateur annule (le fichier contient alors les mesures deja faites).
     */
    public void executer(String plan, List<ConfigurationExperience> configurations, File sortie, int nombreGraines,
                         Suivi suivi) throws IOException {
        if (sortie.getAbsoluteFile().getParentFile() != null) {
            sortie.getAbsoluteFile().getParentFile().mkdirs();
        }
        ecrireInformations(fichierInformations(sortie), plan, nombreGraines, configurations.size());

        List<Tri> tris = CatalogueTris.tous();
        int total = 0;
        for (ConfigurationExperience c : configurations) {
            for (Tri tri : tris) {
                total += estMesure(tri, c) ? nombreGraines : 0;
            }
        }
        suivi.avancer(0, total, "Pr\u00e9paration (chauffe de la machine Java)\u2026");
        BancDEssai.chauffer(tris);

        int fait = 0;
        try (PrintWriter csv = new PrintWriter(new OutputStreamWriter(new FileOutputStream(sortie), StandardCharsets.UTF_8))) {
            csv.println(ENTETE_CSV);
            for (ConfigurationExperience c : configurations) {
                for (int g = 0; g < nombreGraines; g++) {
                    long graine = c.getGraineBase() + g;
                    Generateur generateur = new GenerateurDesordre(c.getTaille(), c.getDesordre(), c.getRepartition(),
                            c.getForme(), graine, GenerateurImpl.NOMBRE_ZONES_DEFAUT);
                    generateur.generer();
                    int[] entree = generateur.getTableau();
                    MesuresDesordre m = generateur.getMesures();
                    String prefixe = String.format(Locale.ROOT, "%s,%d,%s,%s,%d,%d,%d,%.6f,%d,%d,%d,%d,%d,%.3f",
                            c.getExperience(), c.getTaille(), c.getForme().getCode(), c.getRepartition().getCode(),
                            c.getDesordre(), graine, m.getInversions(), m.getTauxInversions(), m.getDescentes(), m.getRem(),
                            m.getExc(), m.getHam(), m.getDeplacementMax(), m.getDeplacementMoyen());
                    String description = String.format(Locale.ROOT, "%d \u00e9l\u00e9ments, d\u00e9sordre %d %% %s (%s), tableau %d/%d",
                            c.getTaille(), c.getDesordre(), c.getRepartition().getLibelle(), c.getForme().getLibelle(),
                            g + 1, nombreGraines);

                    for (Tri tri : tris) {
                        if (!estMesure(tri, c)) {
                            continue;
                        }
                        suivi.verifierAnnulation();
                        suivi.avancer(fait, total, tri.getFiche().getNomAffiche() + " \u2014 " + description);
                        ResultatMesure r = BancDEssai.mesurer(tri, entree, REPETITIONS_CHRONO);
                        if (!r.estTrie()) {
                            throw new IllegalStateException(tri.getNomAlgo() + " n'a pas tri\u00e9 le tableau " + generateur);
                        }
                        csv.println(prefixe + "," + tri.getNomAlgo() + "," + tri.getFiche().getFamille().name() + ","
                                + (tri.getFiche().estStable() ? 1 : 0) + "," + (tri.getFiche().estAdaptatif() ? 1 : 0)
                                + "," + r.versCSV());
                        fait++;
                    }
                    csv.flush();
                }
            }
        }
        suivi.avancer(total, total, "Termin\u00e9");
    }

    /**
     * @param csv le fichier CSV d'une campagne.
     * @return le fichier d'informations associe ({@code xxx_infos.txt}).
     */
    public static File fichierInformations(File csv) {
        return new File(csv.getPath().replaceAll("\\.csv$", "") + "_infos.txt");
    }

    private static void ecrireInformations(File fichier, String plan, int graines, int configurations) throws IOException {
        try (PrintWriter infos = new PrintWriter(new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {
            infos.println("date=" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            infos.println("plan=" + plan);
            infos.println("configurations=" + configurations);
            infos.println("graines=" + graines);
            infos.println("java=" + System.getProperty("java.version") + " (" + System.getProperty("java.vm.name") + ")");
            infos.println("os=" + System.getProperty("os.name") + " " + System.getProperty("os.arch"));
            infos.println("processeurs=" + Runtime.getRuntime().availableProcessors());
            infos.println("memoireMaxMo=" + Runtime.getRuntime().maxMemory() / (1024 * 1024));
            infos.println("repetitionsChrono=" + REPETITIONS_CHRONO + " (mediane, tris de moins de "
                    + BancDEssai.SEUIL_REPETITION_MS + " ms)");
        }
    }
}
