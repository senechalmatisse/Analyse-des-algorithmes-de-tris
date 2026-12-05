package ComparaisonTri.modele.donnees;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Banc d'essai : execute un tri sur une copie d'un tableau, verifie le resultat et mesure le temps.
 * <p>
 * Protocole de mesure du temps :
 * </p>
 * <ul>
 *   <li>une phase de chauffe ({@link #chauffer(List)}) laisse le compilateur JIT optimiser le code
 *       avant toute mesure (sinon les premiers algorithmes mesures sont penalises) ;</li>
 *   <li>la copie du tableau d'entree est faite hors chronometre ;</li>
 *   <li>les tris rapides (moins de {@value #SEUIL_REPETITION_MS} ms) sont repetes et l'on garde la
 *       mediane, plus robuste que la moyenne aux interruptions du systeme.</li>
 * </ul>
 * <p>Les compteurs (comparaisons, acces) sont deterministes : une seule execution suffit.</p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public final class BancDEssai {

    /** En dessous de cette duree, la mesure de temps est repetee. */
    public static final int SEUIL_REPETITION_MS = 50;

    private BancDEssai() {
    }

    /**
     * Mesure un tri sur une copie du tableau d'entree.
     *
     * @param tri          l'algorithme.
     * @param entree       le tableau a trier (non modifie).
     * @param repetitions  nombre maximal d'executions pour la mesure du temps (mediane).
     * @return le resultat de la mesure.
     */
    public static ResultatMesure mesurer(Tri tri, int[] entree, int repetitions) {
        TableauInstrumente tableau = new TableauInstrumente(entree);
        long debut = System.nanoTime();
        tri.trier(tableau);
        long duree = System.nanoTime() - debut;
        boolean trie = tableau.estTrie();

        if (repetitions > 1 && duree < SEUIL_REPETITION_MS * 1_000_000L) {
            long[] durees = new long[repetitions];
            durees[0] = duree;
            for (int r = 1; r < repetitions; r++) {
                TableauInstrumente copie = new TableauInstrumente(entree);
                long d = System.nanoTime();
                tri.trier(copie);
                durees[r] = System.nanoTime() - d;
            }
            Arrays.sort(durees);
            duree = durees[repetitions / 2];
            // Les compteurs du dernier tri sont identiques a ceux du premier (algorithmes deterministes)
        }

        return new ResultatMesure(tri.getNomAlgo(), tri.getDerniersCompteurs(), duree, trie);
    }

    /**
     * Phase de chauffe du compilateur JIT : chaque algorithme trie plusieurs petits tableaux.
     *
     * @param tris les algorithmes a chauffer.
     */
    public static void chauffer(List<Tri> tris) {
        Random aleatoire = new Random(0);
        for (int essai = 0; essai < 40; essai++) {
            int n = 1000 + aleatoire.nextInt(4000);
            int[] valeurs = new int[n];
            for (int i = 0; i < n; i++) {
                switch (essai % 4) {
                    case 0:
                        valeurs[i] = i;                                               // trie
                        break;
                    case 1:
                        valeurs[i] = aleatoire.nextInt(50) == 0 ? aleatoire.nextInt(n) : i; // presque trie
                        break;
                    case 2:
                        valeurs[i] = n - i;                                           // inverse
                        break;
                    default:
                        valeurs[i] = aleatoire.nextInt(n);                            // aleatoire
                        break;
                }
            }
            for (Tri tri : tris) {
                if (tri.getFiche().estQuadratique() && essai % 4 == 3 && n > 2000) {
                    continue; // inutile de chauffer longtemps les tris quadratiques
                }
                tri.trier(new TableauInstrumente(valeurs));
            }
        }
    }
}
