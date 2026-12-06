package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri par cycles (cycle sort).
 * <i>La permutation a appliquer se decompose en cycles ; chaque element est ecrit directement a
 * sa position finale, que l'on obtient en comptant les elements plus petits que lui.</i>
 * <p>
 * Il minimise le nombre d'ecritures : chaque element mal place est ecrit exactement une fois
 * (utile pour les memoires dont l'ecriture est couteuse, comme la memoire flash), au prix de
 * Theta(n^2) comparaisons, quel que soit le desordre.
 * </p>
 *
 * @see TriImplementation
 */
public class TriCycle extends TriImplementation {

    public TriCycle() {
        super(FicheAlgorithme.de("Tri par cycles", Famille.SELECTION)
                .stable(false).adaptatif(false).quadratique(true)
                .complexites("O(n^2)", "O(n^2)", "O(n^2)")
                .description("Place chaque \u00e9l\u00e9ment directement \u00e0 sa position finale en suivant les \u00ab cycles \u00bb de la permutation. Il \u00e9crit le moins possible dans le tableau, au prix de tr\u00e8s nombreuses comparaisons."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();

        for (int debutCycle = 0; debutCycle < n - 1; debutCycle++) {
            int element = t.lire(debutCycle);

            // Position finale de l'element = debutCycle + nombre d'elements plus petits a sa droite
            int position = positionFinale(t, debutCycle, element);
            if (position == debutCycle) {
                continue;
            }

            // On saute les doublons deja places
            while (t.comparerAvec(position, element) == 0) {
                position++;
            }
            int remplace = t.lire(position);
            t.ecrire(position, element);
            element = remplace;

            // On parcourt le reste du cycle jusqu'a revenir au point de depart
            while (position != debutCycle) {
                position = positionFinale(t, debutCycle, element);
                while (t.comparerAvec(position, element) == 0) {
                    position++;
                }
                remplace = t.lire(position);
                t.ecrire(position, element);
                element = remplace;
            }
        }
    }

    private static int positionFinale(TableauInstrumente t, int debutCycle, int element) {
        int position = debutCycle;
        for (int i = debutCycle + 1; i < t.taille(); i++) {
            if (t.comparerAvec(i, element) < 0) {
                position++;
            }
        }
        return position;
    }
}
