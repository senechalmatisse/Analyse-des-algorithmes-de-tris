package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri gnome (stupid sort).
 * <i>Un "gnome" avance tant que les deux elements devant lui sont dans l'ordre ; sinon il les
 * permute et recule d'un pas. C'est un tri par insertion realise uniquement par echanges
 * de voisins, sans boucle imbriquee.</i>
 *
 * @see TriImplementation
 */
public class TriGnome extends TriImplementation {

    public TriGnome() {
        super(FicheAlgorithme.de("Tri gnome", Famille.ECHANGES)
                .stable(true).adaptatif(true).quadratique(true)
                .complexites("O(n)", "O(n^2)", "O(n^2)")
                .description("Avance tant que deux voisins sont bien rang\u00e9s ; sinon il les \u00e9change et recule d'un pas, comme un jardinier qui range ses pots de fleurs. C'est un tri par insertion r\u00e9alis\u00e9 uniquement par \u00e9changes."));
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
