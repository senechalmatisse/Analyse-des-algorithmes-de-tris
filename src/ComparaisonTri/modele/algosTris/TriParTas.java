package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri par tas (heapsort).
 * <i>On organise le tableau en tas binaire (chaque pere est superieur a ses fils), puis on
 * echange repetitivement la racine (le maximum) avec le dernier element du tas, que l'on
 * reduit d'une case avant de retablir la propriete de tas (tamisage).</i>
 * <p>Garanti en O(n log n) et en place, mais pas adaptatif : un tableau deja trie n'est pas
 * plus rapide a trier (la construction du tas detruit l'ordre existant).</p>
 *
 * @see TriImplementation
 */
public class TriParTas extends TriImplementation {

    public TriParTas() {
        super(FicheAlgorithme.de("Tri par tas", Famille.SELECTION)
                .stable(false).adaptatif(false)
                .complexites("O(n log n)", "O(n log n)", "O(n log n)")
                .description("Range les \u00e9l\u00e9ments dans un tas (arbre o\u00f9 chaque parent est plus grand que ses enfants), puis retire le maximum n fois. Toujours en O(n log n), mais il ne profite pas d'un tableau presque tri\u00e9."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        trierPlage(t, 0, t.taille());
    }

    /**
     * Trie par tas la tranche [debut, fin[ (utilise aussi par l'Introsort).
     *
     * @param t     le tableau.
     * @param debut premier indice (inclus).
     * @param fin   dernier indice (exclu).
     */
    static void trierPlage(TableauInstrumente t, int debut, int fin) {
        int taille = fin - debut;

        // Construction du tas : tamisage des noeuds internes, du dernier a la racine
        for (int i = taille / 2 - 1; i >= 0; i--) {
            tamiser(t, debut, i, taille);
        }

        // Extraction repetee du maximum
        for (int dernier = taille - 1; dernier > 0; dernier--) {
            t.echanger(debut, debut + dernier);
            tamiser(t, debut, 0, dernier);
        }
    }

    /**
     * Fait descendre le noeud "noeud" dans le tas [debut, debut + taille[ (indices relatifs).
     */
    private static void tamiser(TableauInstrumente t, int debut, int noeud, int taille) {
        int racine = noeud;

        while (true) {
            int fils = 2 * racine + 1;
            if (fils >= taille) {
                break;
            }

            // Choix du plus grand des deux fils
            if (fils + 1 < taille && t.comparer(debut + fils, debut + fils + 1) < 0) {
                fils++;
            }

            // Si le pere est au moins aussi grand que son plus grand fils, le tas est retabli
            if (t.comparer(debut + racine, debut + fils) >= 0) {
                break;
            }

            t.echanger(debut + racine, debut + fils);
            racine = fils;
        }
    }
}
