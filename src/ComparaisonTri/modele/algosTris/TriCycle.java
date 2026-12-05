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
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class TriCycle extends TriImplementation {

    public TriCycle() {
        super(FicheAlgorithme.de("Tri par cycles", Famille.SELECTION)
                .stable(false).adaptatif(false).quadratique(true)
                .complexites("O(n^2)", "O(n^2)", "O(n^2)")
                .description("Ecrit chaque element directement a sa place finale : nombre d'ecritures minimal."));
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
