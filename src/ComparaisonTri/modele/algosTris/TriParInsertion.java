package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri par insertion.
 * <i>Chaque element est insere a sa place dans la partie deja triee du tableau, en decalant
 * vers la droite les elements plus grands.</i>
 * <p>
 * Le nombre de decalages est exactement le nombre d'inversions I du tableau, et le nombre de
 * comparaisons est compris entre I et I + n - 1 : c'est l'algorithme adaptatif de reference
 * pour les tableaux presque tries (O(n + I)).
 * </p>
 *
 * @see TriImplementation
 */
public class TriParInsertion extends TriImplementation {

    public TriParInsertion() {
        super(FicheAlgorithme.de("Tri par insertion", Famille.INSERTION)
                .stable(true).adaptatif(true).quadratique(true)
                .complexites("O(n)", "O(n^2)", "O(n^2)")
                .description("Prend les \u00e9l\u00e9ments un par un et ins\u00e8re chacun \u00e0 sa place dans la partie d\u00e9j\u00e0 tri\u00e9e, comme on range des cartes dans sa main. Son co\u00fbt d\u00e9pend directement du d\u00e9sordre : il est excellent sur un tableau presque tri\u00e9."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        trierPlage(t, 0, t.taille());
    }

    /**
     * Trie par insertion la tranche [debut, fin[ (utilise aussi par l'Introsort).
     *
     * @param t     le tableau.
     * @param debut premier indice (inclus).
     * @param fin   dernier indice (exclu).
     */
    static void trierPlage(TableauInstrumente t, int debut, int fin) {
        for (int i = debut + 1; i < fin; i++) {
            int cle = t.lire(i);
            int j = i - 1;

            // Decale vers la droite les elements strictement plus grands que la cle
            while (j >= debut) {
                int valeur = t.lire(j);
                if (t.comparerValeurs(valeur, cle) <= 0) {
                    break;
                }
                t.ecrire(j + 1, valeur);
                j--;
            }

            // Insere la cle a sa place (inutile si elle n'a pas bouge)
            if (j + 1 != i) {
                t.ecrire(j + 1, cle);
            }
        }
    }
}
