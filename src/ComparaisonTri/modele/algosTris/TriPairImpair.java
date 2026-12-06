package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri pair-impair (odd-even transposition sort).
 * <i>Alterne une phase ou l'on compare les paires (impair, pair) et une phase ou l'on compare
 * les paires (pair, impair), jusqu'a ce qu'aucune permutation ne soit faite. Les comparaisons
 * d'une meme phase sont independantes : l'algorithme est concu pour les machines paralleles.</i>
 *
 * @see TriImplementation
 */
public class TriPairImpair extends TriImplementation {

    public TriPairImpair() {
        super(FicheAlgorithme.de("Tri pair-impair", Famille.ECHANGES)
                .stable(true).adaptatif(true).quadratique(true)
                .complexites("O(n)", "O(n^2)", "O(n^2)")
                .description("Compare alternativement les paires de voisins (impair, pair) puis (pair, impair) et les \u00e9change si besoin. Con\u00e7u pour les machines parall\u00e8les, il reste quadratique sur un ordinateur ordinaire."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();
        boolean permutation = true;

        while (permutation) {
            permutation = false;

            // Comparaisons impaires-paires : (1,2), (3,4), ...
            for (int i = 1; i + 1 < n; i += 2) {
                if (t.comparer(i, i + 1) > 0) {
                    t.echanger(i, i + 1);
                    permutation = true;
                }
            }

            // Comparaisons paires-impaires : (0,1), (2,3), ...
            for (int i = 0; i + 1 < n; i += 2) {
                if (t.comparer(i, i + 1) > 0) {
                    t.echanger(i, i + 1);
                    permutation = true;
                }
            }
        }
    }
}
