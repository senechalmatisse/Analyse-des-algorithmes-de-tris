package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri par insertion binaire (dichotomique).
 * <i>Comme le tri par insertion, mais la position d'insertion est trouvee par recherche
 * dichotomique dans la partie deja triee.</i>
 * <p>
 * Il illustre la difference entre comparaisons et acces aux donnees : il ne fait que
 * O(n log n) comparaisons, mais toujours O(n^2) deplacements d'elements dans le pire cas.
 * C'est la routine utilisee par Timsort pour allonger les sequences trop courtes.
 * La recherche place l'element apres ses egaux : le tri est stable.
 * </p>
 *
 * @see TriImplementation
 */
public class TriParInsertionBinaire extends TriImplementation {

    public TriParInsertionBinaire() {
        super(FicheAlgorithme.de("Tri par insertion binaire", Famille.INSERTION)
                .stable(true).adaptatif(true).quadratique(true)
                .complexites("O(n log n) comparaisons", "O(n^2) d\u00e9placements", "O(n^2) d\u00e9placements")
                .description("Tri par insertion qui cherche la place de chaque \u00e9l\u00e9ment par dichotomie : il fait peu de comparaisons, mais autant de d\u00e9placements que le tri par insertion."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        trierPlage(t, 0, t.taille(), 0);
    }

    /**
     * Trie la tranche [debut, fin[ en supposant que [debut, debutNonTrie[ est deja triee
     * (meme algorithme que {@code binarySort} de Timsort).
     *
     * @param t            le tableau.
     * @param debut        premier indice (inclus).
     * @param fin          dernier indice (exclu).
     * @param debutNonTrie premier indice de la partie non triee.
     */
    static void trierPlage(TableauInstrumente t, int debut, int fin, int debutNonTrie) {
        if (debutNonTrie == debut) {
            debutNonTrie++;
        }

        for (int i = debutNonTrie; i < fin; i++) {
            int pivot = t.lire(i);

            // Recherche dichotomique : pivot >= tout [debut, gauche[ et pivot < tout [droite, i[
            int gauche = debut;
            int droite = i;
            while (gauche < droite) {
                int milieu = (gauche + droite) >>> 1;
                if (t.comparerValeurs(pivot, t.lire(milieu)) < 0) {
                    droite = milieu;
                } else {
                    gauche = milieu + 1;
                }
            }

            // Decalage de [gauche, i[ d'une case vers la droite, puis insertion
            if (gauche != i) {
                TableauInstrumente.copier(t, gauche, t, gauche + 1, i - gauche);
                t.ecrire(gauche, pivot);
            }
        }
    }
}
