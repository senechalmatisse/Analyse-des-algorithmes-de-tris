package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri a bulles.
 * <i>On compare repetitivement les elements consecutifs et on les permute lorsqu'ils sont mal
 * ordonnes : a chaque passe, le plus grand element restant "remonte" a sa place.</i>
 * <p>
 * Version optimisee : la passe suivante s'arrete a la position du dernier echange (tout ce qui
 * suit est deja a sa place) et le tri s'arrete des qu'une passe n'effectue aucun echange.
 * Le nombre d'echanges est exactement le nombre d'inversions du tableau.
 * </p>
 *
 * @see TriImplementation
 */
public class TriABulles extends TriImplementation {

    public TriABulles() {
        super(FicheAlgorithme.de("Tri \u00e0 bulles", Famille.ECHANGES)
                .stable(true).adaptatif(true).quadratique(true)
                .complexites("O(n)", "O(n^2)", "O(n^2)")
                .description("Parcourt le tableau en \u00e9changeant chaque paire de voisins mal rang\u00e9s : \u00e0 chaque passage, le plus grand \u00e9l\u00e9ment restant \u00ab remonte \u00bb \u00e0 sa place, comme une bulle. Il s'arr\u00eate d\u00e8s qu'un passage ne fait aucun \u00e9change, ce qui le rend rapide sur un tableau d\u00e9j\u00e0 tri\u00e9, mais tr\u00e8s lent sinon."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int fin = t.taille() - 1;

        while (fin > 0) {
            int dernierEchange = 0;

            for (int j = 0; j < fin; j++) {
                // Comparaison des elements adjacents (toujours comptee, qu'elle soit vraie ou fausse)
                if (t.comparer(j, j + 1) > 0) {
                    t.echanger(j, j + 1);
                    dernierEchange = j;
                }
            }

            // Les elements situes apres le dernier echange sont a leur place definitive
            fin = dernierEchange;
        }
    }
}
