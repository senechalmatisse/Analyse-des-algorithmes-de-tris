package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri gnome (stupid sort).
 * <i>Un "gnome" avance tant que les deux elements devant lui sont dans l'ordre ; sinon il les
 * permute et recule d'un pas. C'est un tri par insertion realise uniquement par echanges
 * de voisins, sans boucle imbriquee.</i>
 *
 * @see TriImplementation
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class TriGnome extends TriImplementation {

    public TriGnome() {
        super(FicheAlgorithme.de("Tri gnome", Famille.ECHANGES)
                .stable(true).adaptatif(true).quadratique(true)
                .complexites("O(n)", "O(n^2)", "O(n^2)")
                .description("Avance si le couple est ordonne, sinon echange et recule d'un pas."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();
        int position = 1;

        while (position < n) {
            if (position == 0 || t.comparer(position - 1, position) <= 0) {
                position++;
            } else {
                t.echanger(position - 1, position);
                position--;
            }
        }
    }
}
