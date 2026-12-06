package Execution.Experimentation;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

import ComparaisonTri.modele.application.ConfigurationExperience;
import ComparaisonTri.modele.application.PlanExperience;
import ComparaisonTri.modele.application.ServiceCampagne;
import ComparaisonTri.modele.application.Suivi;
import ComparaisonTri.modele.application.TacheAnnulee;

/**
 * Campagne de mesures en ligne de commande (script {@code runExperimentation.sh}).
 * <p>
 * Pour chaque configuration du plan (taille, forme, repartition, quantite de desordre) et chaque
 * graine, un tableau est genere puis trie par tous les algorithmes du catalogue. Les mesures sont
 * ecrites dans un fichier CSV, analyse ensuite par {@code AnalyseExperimentale.py}. Le travail est
 * fait par {@link ServiceCampagne}, partage avec l'application graphique.
 * </p>
 * <p>Usage : {@code ExecProgramme [plan] [fichierCSV] [nombreGraines]}</p>
 * <ul>
 *   <li><b>quantite</b> : n = 5000, desordre reparti uniformement, quantite de 0 a 100 %, 5 formes ;</li>
 *   <li><b>repartition</b> : n = 5000, 5 repartitions x 5 formes x 3 quantites (5, 20, 50 %) ;</li>
 *   <li><b>taille</b> : n de 500 a 200 000 pour 1 %, 10 % et 100 % de melange uniforme
 *       (tris quadratiques limites a n &lt;= {@value ServiceCampagne#TAILLE_MAX_QUADRATIQUE}) ;</li>
 *   <li><b>complet</b> : les trois plans precedents (plan par defaut) ;</li>
 *   <li><b>rapide</b> : petit plan de verification (quelques secondes).</li>
 * </ul>
 */
public final class ExecProgramme {

    private ExecProgramme() {
    }

    /**
     * Point d'entree de la campagne.
     *
     * @param args plan, fichier CSV de sortie, nombre de graines.
     */
    public static void main(String[] args) {
        String code = args.length > 0 ? args[0] : "complet";
        String fichier = args.length > 1 ? args[1] : "../resultats/campagne.csv";
        int nombreGraines = args.length > 2 ? Integer.parseInt(args[2]) : 3;

        PlanExperience plan = PlanExperience.depuis(code);
        if (plan == null || plan.estPersonnalise()) {
            System.err.println("Plan inconnu : " + code + " (quantite, repartition, taille, complet, rapide)");
            System.exit(1);
        }
        List<ConfigurationExperience> configurations = ServiceCampagne.construirePlan(plan, null);

        final long debut = System.nanoTime();
        Suivi journal = new Suivi() {
            private String precedent = "";

            @Override
            public void avancer(int fait, int total, String message) {
                // une ligne par tableau (et non par algorithme) pour garder un journal lisible
                int separateur = message.indexOf(" \u2014 ");
                String tableau = separateur < 0 ? message : message.substring(separateur + 3);
                if (!tableau.equals(precedent)) {
                    precedent = tableau;
                    System.err.println(String.format(Locale.ROOT, "[%d/%d] %s (%.0f s ecoulees)", fait, total,
                            sansAccents(tableau), (System.nanoTime() - debut) / 1e9));
                }
            }

            @Override
            public boolean estAnnule() {
                return false;
            }
        };

        try {
            new ServiceCampagne().executer(plan.getCode(), configurations, new File(fichier), nombreGraines, journal);
            System.err.println("Campagne terminee : " + fichier);
        } catch (IOException e) {
            System.err.println("Erreur d'ecriture : " + e.getMessage());
            System.exit(1);
        } catch (TacheAnnulee e) {
            System.exit(2);
        }
    }

    private static String sansAccents(String texte) {
        return java.text.Normalizer.normalize(texte, java.text.Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "");
    }
}
