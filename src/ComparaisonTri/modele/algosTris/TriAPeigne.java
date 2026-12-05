package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri a peigne (comb sort).
 * <i>Variante du tri a bulles qui compare des elements separes par un intervalle, divise par
 * 1,3 a chaque passe. Les "tortues" (petits elements en fin de tableau) avancent ainsi tres vite.
 * Quand l'intervalle vaut 1, c'est un tri a bulles qui s'arrete des qu'une passe n'echange rien.</i>
 *
 * @see TriImplementation
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class TriAPeigne extends TriImplementation {

    /** Facteur de reduction de l'intervalle (valeur empirique classique). */
    private static final double FACTEUR_REDUCTION = 1.3;

    public TriAPeigne() {
        super(FicheAlgorithme.de("Tri \u00e0 peigne", Famille.ECHANGES)
                .stable(false).adaptatif(false)
                .complexites("O(n log n)", "~O(n log n) (empirique)", "O(n^2)")
                .description("Tri a bulles avec un intervalle de comparaison divise par 1,3 a chaque passe."));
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
