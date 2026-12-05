package Execution.Experimentation;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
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
 * Campagne d'experimentations : mesure tous les algorithmes sur un plan d'experiences et ecrit
 * une ligne CSV par (configuration, graine, algorithme). Le fichier est ensuite analyse par
 * {@code ComparaisonTri/vue/AnalyseExperimentale.py}.
 * <p>Usage : {@code ExecProgramme [plan] [fichierCSV] [nombreGraines]}</p>
 * <ul>
 *   <li><b>quantite</b> : n = 5000, desordre reparti uniformement, quantite de 0 a 100 %, 5 formes ;</li>
 *   <li><b>repartition</b> : n = 5000, 5 repartitions x 5 formes x 3 quantites (5, 20, 50 %) ;</li>
 *   <li><b>taille</b> : n de 500 a 200 000 pour 1 %, 10 % et 100 % de melange uniforme
 *       (tris quadratiques limites a n &lt;= {@value #TAILLE_MAX_QUADRATIQUE}) ;</li>
 *   <li><b>complet</b> : les trois plans precedents (plan par defaut) ;</li>
 *   <li><b>rapide</b> : petit plan de verification (quelques secondes).</li>
 * </ul>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class ExecProgramme {

    /** Taille maximale pour les tris quadratiques dans le plan "taille". */
    public static final int TAILLE_MAX_QUADRATIQUE = 20_000;

    /** Nombre de repetitions pour la mesure du temps des tris rapides (mediane). */
    private static final int REPETITIONS_CHRONO = 5;

    private static final int[] QUANTITES = {0, 1, 2, 5, 10, 20, 30, 50, 75, 100};
    private static final int[] QUANTITES_REPARTITION = {5, 20, 50};
    private static final int[] TAILLES = {500, 1000, 2000, 5000, 10000, 20000, 50000, 100000, 200000};
    private static final int[] QUANTITES_TAILLE = {1, 10, 100};

    /** Une configuration du generateur. */
    private static final class Configuration {
        final String experience;
        final int taille;
        final FormeDesordre forme;
        final RepartitionDesordre repartition;
        final int desordre;

        Configuration(String experience, int taille, FormeDesordre forme, RepartitionDesordre repartition, int desordre) {
            this.experience = experience;
            this.taille = taille;
            this.forme = forme;
            this.repartition = repartition;
            this.desordre = desordre;
        }
    }

    /**
     * Point d'entree de la campagne.
     *
     * @param args plan, fichier CSV de sortie, nombre de graines.
     */
    public static void main(String[] args) {
        String plan = args.length > 0 ? args[0] : "complet";
        String fichier = args.length > 1 ? args[1] : "../resultats/campagne.csv";
        int nombreGraines = args.length > 2 ? Integer.parseInt(args[2]) : 3;

        List<Configuration> configurations = construirePlan(plan);
        if (configurations.isEmpty()) {
            System.err.println("Plan inconnu : " + plan + " (quantite, repartition, taille, complet, rapide)");
            System.exit(1);
        }

        try {
            executer(configurations, fichier, nombreGraines, plan);
        } catch (IOException e) {
            System.err.println("Erreur d'ecriture : " + e.getMessage());
            System.exit(1);
        }
    }

    private static List<Configuration> construirePlan(String plan) {
        List<Configuration> liste = new ArrayList<>();
        boolean complet = plan.equals("complet");

        if (complet || plan.equals("quantite")) {
            for (FormeDesordre forme : FormeDesordre.values()) {
                for (int q : QUANTITES) {
                    liste.add(new Configuration("quantite", 5000, forme, RepartitionDesordre.UNIFORME, q));
                }
            }
        }
        if (complet || plan.equals("repartition")) {
            for (FormeDesordre forme : FormeDesordre.values()) {
                for (RepartitionDesordre repartition : RepartitionDesordre.values()) {
                    for (int q : QUANTITES_REPARTITION) {
                        liste.add(new Configuration("repartition", 5000, forme, repartition, q));
                    }
                }
            }
        }
        if (complet || plan.equals("taille")) {
            for (int q : QUANTITES_TAILLE) {
                for (int n : TAILLES) {
                    liste.add(new Configuration("taille", n, FormeDesordre.MELANGE, RepartitionDesordre.UNIFORME, q));
                }
            }
        }
        if (plan.equals("rapide")) {
            for (FormeDesordre forme : FormeDesordre.values()) {
                for (int q : new int[]{0, 10, 100}) {
                    liste.add(new Configuration("rapide", 500, forme, RepartitionDesordre.UNIFORME, q));
                }
            }
        }
        return liste;
    }

    private static void executer(List<Configuration> configurations, String fichier, int nombreGraines, String plan)
            throws IOException {
        File sortie = new File(fichier);
        if (sortie.getParentFile() != null) {
            sortie.getParentFile().mkdirs();
        }
        ecrireInformations(new File(sortie.getPath().replaceAll("\\.csv$", "") + "_infos.txt"), plan, nombreGraines,
                configurations.size());

        List<Tri> tris = CatalogueTris.tous();
        System.err.println("Chauffe de la JVM...");
        BancDEssai.chauffer(tris);

        long debut = System.nanoTime();
        int total = configurations.size() * nombreGraines;
        int fait = 0;

        try (PrintWriter csv = new PrintWriter(new FileWriter(sortie))) {
            csv.println("experience,taille,forme,repartition,desordre,graine,inversions,tauxInversions,descentes,rem,exc,ham,"
                    + "deplacementMax,deplacementMoyen,algorithme,famille,stable,adaptatif," + ResultatMesure.enteteCSV());

            for (Configuration c : configurations) {
                for (int g = 1; g <= nombreGraines; g++) {
                    Generateur generateur = new GenerateurDesordre(c.taille, c.desordre, c.repartition, c.forme, g,
                            GenerateurImpl.NOMBRE_ZONES_DEFAUT);
                    generateur.generer();
                    int[] entree = generateur.getTableau();
                    MesuresDesordre m = generateur.getMesures();
                    String prefixe = String.format(Locale.ROOT, "%s,%d,%s,%s,%d,%d,%d,%.6f,%d,%d,%d,%d,%d,%.3f",
                            c.experience, c.taille, c.forme.getCode(), c.repartition.getCode(), c.desordre, g,
                            m.getInversions(), m.getTauxInversions(), m.getDescentes(), m.getRem(), m.getExc(),
                            m.getHam(), m.getDeplacementMax(), m.getDeplacementMoyen());

                    for (Tri tri : tris) {
                        if (c.experience.equals("taille") && tri.getFiche().estQuadratique()
                                && c.taille > TAILLE_MAX_QUADRATIQUE) {
                            continue;
                        }
                        ResultatMesure r = BancDEssai.mesurer(tri, entree, REPETITIONS_CHRONO);
                        if (!r.estTrie()) {
                            throw new IllegalStateException(tri.getNomAlgo() + " n'a pas trie le tableau " + generateur);
                        }
                        csv.println(prefixe + "," + tri.getNomAlgo() + "," + tri.getFiche().getFamille().name() + ","
                                + (tri.getFiche().estStable() ? 1 : 0) + "," + (tri.getFiche().estAdaptatif() ? 1 : 0)
                                + "," + r.versCSV());
                    }
                    csv.flush();

                    fait++;
                    double ecoule = (System.nanoTime() - debut) / 1e9;
                    System.err.println(String.format(Locale.ROOT, "[%d/%d] %s n=%d %s %s %d%% graine=%d (%.0f s ecoulees)",
                            fait, total, c.experience, c.taille, c.forme.getCode(), c.repartition.getCode(),
                            c.desordre, g, ecoule));
                }
            }
        }
        System.err.println("Campagne terminee : " + sortie.getPath());
    }

    private static void ecrireInformations(File fichier, String plan, int graines, int configurations) throws IOException {
        try (PrintWriter infos = new PrintWriter(new FileWriter(fichier))) {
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
