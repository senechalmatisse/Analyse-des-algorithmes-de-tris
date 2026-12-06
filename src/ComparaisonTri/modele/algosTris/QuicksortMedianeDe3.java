package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri rapide avec pivot "mediane de trois" et partition de Hoare.
 * <i>Le pivot est la mediane du premier, du milieu et du dernier element : sur un tableau trie,
 * c'est exactement l'element median, et les partitions sont parfaitement equilibrees.</i>
 * <p>
 * La partition de Hoare s'arrete sur les elements egaux au pivot, ce qui evite aussi la
 * degenerescence en presence de nombreux doublons. On trie recursivement la plus petite partie
 * et on boucle sur la plus grande : la pile d'appels reste en O(log n).
 * </p>
 *
 * @see Quicksort
 * @see TriImplementation
 */
public class QuicksortMedianeDe3 extends TriImplementation {

    public QuicksortMedianeDe3() {
        super(FicheAlgorithme.de("Quicksort (m\u00e9diane de 3)", Famille.PARTITION)
                .stable(false).adaptatif(false)
                .complexites("O(n log n)", "O(n log n)", "O(n^2) (rare)")
                .memoire("O(log n)")
                .description("Tri rapide dont le pivot est la m\u00e9diane du premier, du milieu et du dernier \u00e9l\u00e9ment : ce choix \u00e9vite le pire cas sur un tableau tri\u00e9 ou invers\u00e9."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        trier(t, 0, t.taille() - 1);
    }

    private static void trier(TableauInstrumente t, int debut, int fin) {
        while (debut < fin) {
            int j = partitionner(t, debut, fin);
            // Recursion sur la plus petite partie, boucle sur la plus grande
            if (j - debut < fin - j - 1) {
                trier(t, debut, j);
                debut = j + 1;
            } else {
                trier(t, j + 1, fin);
                fin = j;
            }
        }
    }

    /**
     * Partition de Hoare de [debut, fin] (bornes incluses, fin &gt; debut) avec pivot mediane de 3.
     * Apres l'appel, tout element de [debut, j] est &lt;= a tout element de [j+1, fin].
     *
     * @param t     le tableau.
     * @param debut premier indice.
     * @param fin   dernier indice.
     * @return l'indice j de separation (debut &lt;= j &lt; fin).
     */
    static int partitionner(TableauInstrumente t, int debut, int fin) {
        int milieu = debut + (fin - debut) / 2;

        if (fin - debut >= 2) {
            // Ordonne t[debut] <= t[milieu] <= t[fin] : la mediane se retrouve au milieu
            if (t.comparer(milieu, debut) < 0) {
                t.echanger(milieu, debut);
            }
            if (t.comparer(fin, debut) < 0) {
                t.echanger(fin, debut);
            }
            if (t.comparer(fin, milieu) < 0) {
                t.echanger(fin, milieu);
            }
        }

        int pivot = t.lire(milieu);
        int i = debut - 1;
        int j = fin + 1;

        while (true) {
            do {
                i++;
            } while (t.comparerAvec(i, pivot) < 0);

            do {
                j--;
            } while (t.comparerAvec(j, pivot) > 0);

            if (i >= j) {
                return j;
            }
            t.echanger(i, j);
        }
    }
}
