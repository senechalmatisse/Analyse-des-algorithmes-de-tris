package Execution;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import ComparaisonTri.controleur.VerifParams;
import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.donnees.BancDEssai;
import ComparaisonTri.modele.donnees.ResultatMesure;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.generateur.MesuresDesordre;

/**
 * Execution d'une comparaison de tous les algorithmes pour une configuration du generateur.
 * <p>
 * Chaque execution utilise un <b>nouveau tableau</b> (graine + numero d'execution) : la dispersion
 * observee reflete donc la variabilite des donnees, et pas seulement le bruit du chronometre
 * (l'ancienne version triait 50 fois le meme tableau). Les resultats sont exportes dans
 * {@value #FICHIER_RESULTATS_JSON} (toutes les executions) et {@value #FICHIER_RESULTATS_MOYENS_JSON}
 * (moyennes), lus par les vues Python.
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public abstract class ExecProgrammeAbs {

    /** Chemin du fichier de configuration des parametres d'execution (ecrit par l'interface Python). */
    private static final String CHEMIN_PARAM = "Execution/Configuration/parametres.txt";

    /** Fichiers JSON produits. */
    public static final String FICHIER_RESULTATS_MOYENS_JSON = "ComparaisonTri/modele/donnees/resultatsMoyensTris.json";
    public static final String FICHIER_RESULTATS_JSON = "ComparaisonTri/modele/donnees/resultatsTris.json";

    /** Nombre d'executions (tableaux differents) par algorithme. */
    protected static final int NOMBRE_EXECUTIONS = 20;

    /** Budget de temps par algorithme : au-dela, on arrete les repetitions (au moins une execution). */
    protected static final double BUDGET_SECONDES_PAR_ALGO = 3.0;

    /** Au-dela de cette taille, les tris quadratiques sont ignores (plusieurs minutes par execution). */
    protected static final int TAILLE_MAX_QUADRATIQUE = 100_000;

    /**
     * Methode pour executer le programme.
     *
     * @param args parametres du generateur ; s'ils sont absents, ils sont lus dans le fichier de configuration.
     */
    protected void executer(String[] args) {
        String[] params = (args != null && args.length >= 4) ? args : VerifParams.lireParametres(CHEMIN_PARAM);
        if (params == null || !VerifParams.parametresValides(params)) {
            System.err.println("Parametres attendus : generateur taille desordre repartition [graine] [nombreZones]");
            System.exit(1);
        }

        try {
            Generateur premier = VerifParams.creerGenerateur(params);
            comparerTousLesTris(premier, params);
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Mesure tous les algorithmes sur NOMBRE_EXECUTIONS tableaux generes avec la meme configuration.
     */
    @SuppressWarnings("unchecked")
    private void comparerTousLesTris(Generateur premier, String[] params) {
        List<Tri> tris = CatalogueTris.tous();
        int n = premier.getTaille();
        long graine = premier.getGraine();

        System.out.println("Generateur : " + premier);
        System.out.println("Desordre mesure (1er tableau) : " + premier.getMesures());
        System.out.println("Chauffe de la JVM...");
        BancDEssai.chauffer(tris);

        // Tableaux d'entree : un par execution (graines consecutives)
        List<int[]> entrees = new ArrayList<>();
        for (int e = 0; e < NOMBRE_EXECUTIONS; e++) {
            String[] p = params.clone();
            p = ajusterGraine(p, graine + e);
            entrees.add(VerifParams.creerGenerateur(p).getTableau());
        }

        Map<String, List<ResultatMesure>> resultats = new LinkedHashMap<>();
        for (Tri tri : tris) {
            if (tri.getFiche().estQuadratique() && n > TAILLE_MAX_QUADRATIQUE) {
                System.out.println(String.format("%-24s ignore (quadratique, n > %d)", tri.getNomAlgo(), TAILLE_MAX_QUADRATIQUE));
                continue;
            }
            List<ResultatMesure> mesures = new ArrayList<>();
            double total = 0;
            for (int[] entree : entrees) {
                ResultatMesure r = BancDEssai.mesurer(tri, entree, 1);
                if (!r.estTrie()) {
                    throw new IllegalStateException(tri.getNomAlgo() + " n'a pas trie le tableau !");
                }
                mesures.add(r);
                total += r.getTempsExecution();
                if (total > BUDGET_SECONDES_PAR_ALGO) {
                    break;
                }
            }
            resultats.put(tri.getNomAlgo(), mesures);
            System.out.println(String.format(Locale.ROOT, "%-24s %2d execution(s), comparaisons moy. = %,.0f, temps moy. = %.3f ms",
                    tri.getNomAlgo(), mesures.size(), moyenne(mesures, "comparaisons"), 1000 * moyenne(mesures, "temps")));
        }

        // Export JSON
        JSONObject resultatsJSON = new JSONObject();
        JSONObject moyennesJSON = new JSONObject();
        for (Map.Entry<String, List<ResultatMesure>> entree : resultats.entrySet()) {
            JSONArray liste = new JSONArray();
            for (ResultatMesure r : entree.getValue()) {
                liste.add(r.versJSON());
            }
            resultatsJSON.put(entree.getKey(), liste);

            List<ResultatMesure> m = entree.getValue();
            JSONObject moyennes = new JSONObject();
            moyennes.put("tempsExecution", moyenne(m, "temps"));
            moyennes.put("comparaisons", moyenne(m, "comparaisons"));
            moyennes.put("assignations", moyenne(m, "ecritures"));
            moyennes.put("lectures", moyenne(m, "lectures"));
            moyennes.put("ecritures", moyenne(m, "ecritures"));
            moyennes.put("accesAuxiliaires", moyenne(m, "aux"));
            moyennes.put("acces", moyenne(m, "acces"));
            moyennes.put("executions", m.size());
            moyennesJSON.put(entree.getKey(), moyennes);
        }
        exporterJSON(premier, resultatsJSON, FICHIER_RESULTATS_JSON);
        exporterJSON(premier, moyennesJSON, FICHIER_RESULTATS_MOYENS_JSON);
    }

    /** Remplace (ou ajoute) la graine dans les parametres. */
    private static String[] ajusterGraine(String[] params, long graine) {
        String[] p = new String[Math.max(5, params.length)];
        System.arraycopy(params, 0, p, 0, params.length);
        p[4] = Long.toString(graine);
        return p;
    }

    private static double moyenne(List<ResultatMesure> mesures, String mesure) {
        double somme = 0;
        for (ResultatMesure r : mesures) {
            switch (mesure) {
                case "temps":
                    somme += r.getTempsExecution();
                    break;
                case "comparaisons":
                    somme += r.getNombreComparaisons();
                    break;
                case "lectures":
                    somme += r.getLectures();
                    break;
                case "ecritures":
                    somme += r.getEcritures();
                    break;
                case "aux":
                    somme += r.getLecturesAuxiliaires() + r.getEcrituresAuxiliaires();
                    break;
                default:
                    somme += r.getAcces();
                    break;
            }
        }
        return mesures.isEmpty() ? 0 : somme / mesures.size();
    }

    /**
     * Exporte les resultats et la description du generateur au format JSON.
     *
     * @param generateur    le generateur (premier tableau).
     * @param resultatsJSON les resultats par algorithme.
     * @param fichier       le chemin du fichier produit.
     */
    @SuppressWarnings("unchecked")
    public static void exporterJSON(Generateur generateur, JSONObject resultatsJSON, String fichier) {
        JSONObject racine = new JSONObject();
        racine.put("nomGenerateur", generateur.getNomGen());
        racine.put("tailleTableau", generateur.getTaille());
        racine.put("desordre", generateur.getDesordre());
        racine.put("repartition", generateur.getRepartition());
        racine.put("forme", generateur.getForme());
        racine.put("graine", generateur.getGraine());
        racine.put("executions", NOMBRE_EXECUTIONS);

        MesuresDesordre m = generateur.getMesures();
        JSONObject mesures = new JSONObject();
        mesures.put("inversions", m.getInversions());
        mesures.put("tauxInversions", m.getTauxInversions());
        mesures.put("descentes", m.getDescentes());
        mesures.put("rem", m.getRem());
        mesures.put("exc", m.getExc());
        mesures.put("ham", m.getHam());
        mesures.put("deplacementMax", m.getDeplacementMax());
        racine.put("mesuresDesordre", mesures);
        racine.put("resultats", resultatsJSON);

        try (FileWriter ecrivain = new FileWriter(fichier)) {
            ecrivain.write(racine.toJSONString());
            System.out.println("Resultats exportes dans " + fichier);
        } catch (IOException e) {
            System.err.println("Impossible d'ecrire " + fichier + " : " + e.getMessage());
        }
    }
}
