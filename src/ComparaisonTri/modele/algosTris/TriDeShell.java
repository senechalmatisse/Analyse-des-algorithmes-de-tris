package ComparaisonTri.modele.algosTris;

import java.util.ArrayList;
import java.util.List;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri de Shell.
 * <i>Amelioration du tri par insertion : on trie d'abord par insertion les sous-suites d'elements
 * distants de h (h-tri), pour des valeurs de h decroissantes jusqu'a 1. Les grands ecarts deplacent
 * rapidement les elements loin de leur place, le dernier passage (h = 1) est un tri par insertion
 * sur un tableau presque trie.</i>
 * <p>
 * Suite d'ecarts de Ciura (2001) : 1, 4, 10, 23, 57, 132, 301, 701, 1750, prolongee par
 * h(k+1) = floor(2,25 h(k)). Elle est nettement meilleure que la suite d'origine n/2, n/4, ...
 * (utilisee dans la version precedente du projet), dont le pire cas est en O(n^2).
 * </p>
 *
 * @see TriImplementation
 */
public class TriDeShell extends TriImplementation {

    private static final int[] ECARTS_CIURA = {1, 4, 10, 23, 57, 132, 301, 701, 1750};

    public TriDeShell() {
        super(FicheAlgorithme.de("Tri de Shell", Famille.INSERTION)
                .stable(false).adaptatif(true)
                .complexites("O(n log n)", "~O(n^1,25) (empirique)", "inconnue (suite de Ciura)")
                .description("Tri par insertion appliqu\u00e9 d'abord \u00e0 des \u00e9l\u00e9ments \u00e9loign\u00e9s (\u00e9cart h), puis \u00e0 des \u00e9l\u00e9ments de plus en plus proches (suite de Ciura). Les grands d\u00e9placements se font en peu d'op\u00e9rations."));
    }

    /**
     * Calcule la suite d'ecarts utilisee pour un tableau de taille n (ordre decroissant).
     *
     * @param n la taille du tableau.
     * @return les ecarts strictement inferieurs a n, du plus grand au plus petit.
     */
    static List<Integer> ecarts(int n) {
        List<Integer> croissants = new ArrayList<>();
        for (int ecart : ECARTS_CIURA) {
            if (ecart < n) {
                croissants.add(ecart);
            }
        }
        long ecart = ECARTS_CIURA[ECARTS_CIURA.length - 1];
        while (true) {
            ecart = (long) Math.floor(ecart * 2.25);
            if (ecart >= n) {
                break;
            }
            croissants.add((int) ecart);
        }
        List<Integer> decroissants = new ArrayList<>();
        for (int k = croissants.size() - 1; k >= 0; k--) {
            decroissants.add(croissants.get(k));
        }
        return decroissants;
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();

        for (int ecart : ecarts(n)) {
            // h-tri : tri par insertion des elements distants de "ecart"
            for (int i = ecart; i < n; i++) {
                int cle = t.lire(i);
                int j = i;

                while (j >= ecart) {
                    int valeur = t.lire(j - ecart);
                    if (t.comparerValeurs(valeur, cle) <= 0) {
                        break;
                    }
                    t.ecrire(j, valeur);
                    j -= ecart;
                }

                if (j != i) {
                    t.ecrire(j, cle);
                }
            }
        }
    }
}
