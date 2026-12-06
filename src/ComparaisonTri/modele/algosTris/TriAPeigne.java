package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri a peigne (comb sort).
 * <i>Variante du tri a bulles qui compare des elements separes par un intervalle, divise par
 * 1,3 a chaque passe. Les "tortues" (petits elements en fin de tableau) avancent ainsi tres vite.
 * Quand l'intervalle vaut 1, c'est un tri a bulles qui s'arrete des qu'une passe n'echange rien.</i>
 *
 * @see TriImplementation
 */
public class TriAPeigne extends TriImplementation {

    /** Facteur de reduction de l'intervalle (valeur empirique classique). */
    private static final double FACTEUR_REDUCTION = 1.3;

    public TriAPeigne() {
        super(FicheAlgorithme.de("Tri \u00e0 peigne", Famille.ECHANGES)
                .stable(false).adaptatif(false)
                .complexites("O(n log n)", "~O(n log n) (empirique)", "O(n^2)")
                .description("Tri \u00e0 bulles qui compare d'abord des \u00e9l\u00e9ments \u00e9loign\u00e9s, puis de plus en plus proches (l'\u00e9cart est divis\u00e9 par 1,3 \u00e0 chaque passage). Les petits \u00e9l\u00e9ments situ\u00e9s \u00e0 la fin sont ainsi ramen\u00e9s tr\u00e8s vite vers le d\u00e9but."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();
        int intervalle = n;
        boolean echange = true;

        while (intervalle > 1 || echange) {
            // Reduction de l'intervalle d'environ 30 % (au minimum 1)
            intervalle = Math.max(1, (int) (intervalle / FACTEUR_REDUCTION));
            echange = false;

            for (int i = 0; i + intervalle < n; i++) {
                if (t.comparer(i, i + intervalle) > 0) {
                    t.echanger(i, i + intervalle);
                    echange = true;
                }
            }
        }
    }
}
