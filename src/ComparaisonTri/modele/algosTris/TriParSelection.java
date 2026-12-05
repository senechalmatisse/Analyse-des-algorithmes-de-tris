package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri par selection.
 * <i>On cherche le plus petit element du tableau pour le mettre en premier, puis on repart du
 * second element pour chercher le plus petit des elements restants, etc.</i>
 * <p>
 * Il effectue toujours exactement n(n-1)/2 comparaisons, quel que soit l'ordre initial :
 * il est totalement insensible au desordre en comparaisons, mais fait au plus n-1 echanges.
 * </p>
 *
 * @see TriImplementation
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class TriParSelection extends TriImplementation {

    public TriParSelection() {
        super(FicheAlgorithme.de("Tri par s\u00e9lection", Famille.SELECTION)
                .stable(false).adaptatif(false).quadratique(true)
                .complexites("O(n^2)", "O(n^2)", "O(n^2)")
                .description("Place a chaque etape le minimum des elements restants ; au plus n-1 echanges."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();

        for (int i = 0; i < n - 1; i++) {
            int indiceMin = i;
            int valeurMin = t.lire(i);

            for (int j = i + 1; j < n; j++) {
                int valeur = t.lire(j);
                if (t.comparerValeurs(valeur, valeurMin) < 0) {
                    indiceMin = j;
                    valeurMin = valeur;
                }
            }

            if (indiceMin != i) {
                t.echanger(i, indiceMin);
            }
        }
    }
}
