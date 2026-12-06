package ComparaisonTri.modele.application;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.donnees.BancDEssai;
import ComparaisonTri.modele.donnees.ResultatMesure;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.generateur.MesuresDesordre;

/**
 * Compare tous les algorithmes sur plusieurs tableaux generes avec les memes parametres.
 * <p>Utilise par l'application graphique comme par le programme en ligne de commande.</p>
 */
public final class ServiceComparaison {

    /** Au-dela de cette taille, les tris quadratiques sont ignores sauf demande explicite. */
    public static final int TAILLE_MAX_QUADRATIQUE = 20_000;

    /** Budget de temps par algorithme : au-dela, on arrete les repetitions (au moins une mesure). */
    public static final double BUDGET_SECONDES_PAR_ALGO = 3.0;

    private static boolean chauffe = false;

    /**
     * Lance la comparaison.
     *
     * @param parametres          les parametres des tableaux.
     * @param nombreTableaux      le nombre de tableaux differents (graines consecutives).
     * @param inclureTrisLents    vrai pour mesurer les tris quadratiques meme au-dela de
     *                            {@value #TAILLE_MAX_QUADRATIQUE} elements.
     * @param suivi               avancement et annulation.
     * @return les resultats.
     * @throws TacheAnnulee si l'utilisateur annule.
     */
    public ResultatsComparaison comparer(ParametresTableau parametres, int nombreTableaux, boolean inclureTrisLents,
                                         Suivi suivi) {
        long debut = System.nanoTime();
        List<Tri> tris = CatalogueTris.tous();
        int total = tris.size() * nombreTableaux;

        // Chauffe du compilateur JIT : une seule fois par session
        if (!chauffe) {
            suivi.avancer(0, total, "Pr\u00e9paration (chauffe de la machine Java)\u2026");
            BancDEssai.chauffer(tris);
            chauffe = true;
        }

        // Tableaux d'entree
        suivi.avancer(0, total, "G\u00e9n\u00e9ration des tableaux\u2026");
        List<int[]> entrees = new ArrayList<>();
        List<MesuresDesordre> desordres = new ArrayList<>();
        for (int k = 0; k < nombreTableaux; k++) {
            suivi.verifierAnnulation();
            Generateur g = parametres.generateur(k);
            entrees.add(g.getTableau());
            desordres.add(g.getMesures());
        }

        Map<String, List<ResultatMesure>> mesures = new LinkedHashMap<>();
        List<String> ignores = new ArrayList<>();
        int fait = 0;
        for (Tri tri : tris) {
            if (tri.getFiche().estQuadratique() && parametres.getTaille() > TAILLE_MAX_QUADRATIQUE && !inclureTrisLents) {
                ignores.add(tri.getNomAlgo());
                fait += nombreTableaux;
                continue;
            }
            List<ResultatMesure> liste = new ArrayList<>();
            double cumul = 0;
            for (int[] entree : entrees) {
                suivi.verifierAnnulation();
                suivi.avancer(fait, total, tri.getFiche().getNomAffiche() + " : tableau " + (liste.size() + 1)
                        + " sur " + nombreTableaux);
                ResultatMesure r = BancDEssai.mesurer(tri, entree, 1);
                if (!r.estTrie()) {
                    throw new IllegalStateException(tri.getNomAlgo() + " n'a pas tri\u00e9 le tableau.");
                }
                liste.add(r);
                fait++;
                cumul += r.getTempsExecution();
                if (cumul > BUDGET_SECONDES_PAR_ALGO) {
                    fait += nombreTableaux - liste.size();
                    break;
                }
            }
            mesures.put(tri.getNomAlgo(), liste);
        }
        suivi.avancer(total, total, "Termin\u00e9");

        return new ResultatsComparaison(parametres, desordres, nombreTableaux, mesures, ignores,
                (System.nanoTime() - debut) / 1e9);
    }
}
