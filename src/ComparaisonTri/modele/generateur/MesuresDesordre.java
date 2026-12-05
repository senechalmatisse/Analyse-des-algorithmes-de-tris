package ComparaisonTri.modele.generateur;

import java.util.Arrays;

/**
 * Mesures classiques du desordre (presortedness) d'un tableau, calculees en O(n log n).
 * <p>
 * Le "pourcentage de desordre" demande au generateur ne suffit pas a decrire le desordre reel :
 * 30 % d'elements deplaces au debut ou a la fin du tableau ne representent pas du tout le meme
 * nombre d'inversions. Ces mesures (Mannila 1985, Estivill-Castro et Wood 1992) permettent de
 * relier le cout de chaque algorithme a une grandeur objective.
 * </p>
 * <ul>
 *   <li><b>Inv</b> : nombre d'inversions (couples i &lt; j avec t[i] &gt; t[j]) ;</li>
 *   <li><b>Runs</b> : nombre de descentes (t[i] &gt; t[i+1]), c'est-a-dire de sequences croissantes - 1 ;</li>
 *   <li><b>Rem</b> : nombre minimal d'elements a retirer pour obtenir une suite triee
 *       (n - plus longue sous-suite croissante) ;</li>
 *   <li><b>Exc</b> : nombre minimal d'echanges pour trier (n - nombre de cycles de la permutation) ;</li>
 *   <li><b>Ham</b> : nombre d'elements qui ne sont pas a leur place finale ;</li>
 *   <li><b>Max</b> : plus grande distance entre la position d'un element et sa place finale.</li>
 * </ul>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public final class MesuresDesordre {

    private final int taille;
    private final long inversions;
    private final int descentes;
    private final int rem;
    private final int exc;
    private final int ham;
    private final int deplacementMax;
    private final double deplacementMoyen;

    private MesuresDesordre(int taille, long inversions, int descentes, int rem, int exc, int ham,
                            int deplacementMax, double deplacementMoyen) {
        this.taille = taille;
        this.inversions = inversions;
        this.descentes = descentes;
        this.rem = rem;
        this.exc = exc;
        this.ham = ham;
        this.deplacementMax = deplacementMax;
        this.deplacementMoyen = deplacementMoyen;
    }

    /**
     * Calcule toutes les mesures de desordre d'un tableau (le tableau n'est pas modifie).
     *
     * @param tableau le tableau a analyser.
     * @return les mesures.
     */
    public static MesuresDesordre calculer(int[] tableau) {
        int n = tableau.length;

        // Rangs stables : rang[i] = position finale de l'element d'indice i
        long[] couples = new long[n];
        for (int i = 0; i < n; i++) {
            couples[i] = ((long) tableau[i] << 32) | i;
        }
        Arrays.sort(couples);
        int[] rang = new int[n];
        for (int r = 0; r < n; r++) {
            rang[(int) couples[r]] = r;
        }

        // Descentes
        int descentes = 0;
        for (int i = 0; i + 1 < n; i++) {
            if (tableau[i] > tableau[i + 1]) {
                descentes++;
            }
        }

        // Ham, Max et deplacement moyen
        int ham = 0;
        int deplacementMax = 0;
        long sommeDeplacements = 0;
        for (int i = 0; i < n; i++) {
            int d = Math.abs(rang[i] - i);
            if (d != 0) {
                ham++;
            }
            sommeDeplacements += d;
            deplacementMax = Math.max(deplacementMax, d);
        }

        // Exc : n - nombre de cycles de la permutation des rangs
        boolean[] vu = new boolean[n];
        int cycles = 0;
        for (int i = 0; i < n; i++) {
            if (!vu[i]) {
                cycles++;
                int j = i;
                while (!vu[j]) {
                    vu[j] = true;
                    j = rang[j];
                }
            }
        }

        return new MesuresDesordre(n, compterInversions(tableau), descentes, n - plusLongueSousSuiteCroissante(tableau),
                n - cycles, ham, deplacementMax, n == 0 ? 0.0 : (double) sommeDeplacements / n);
    }

    /** Nombre d'inversions par tri fusion, en O(n log n). */
    private static long compterInversions(int[] tableau) {
        int[] copie = Arrays.copyOf(tableau, tableau.length);
        int[] tampon = new int[tableau.length];
        return compterInversions(copie, tampon, 0, copie.length);
    }

    private static long compterInversions(int[] t, int[] tampon, int debut, int fin) {
        if (fin - debut < 2) {
            return 0;
        }
        int milieu = (debut + fin) >>> 1;
        long total = compterInversions(t, tampon, debut, milieu) + compterInversions(t, tampon, milieu, fin);
        int i = debut;
        int j = milieu;
        int k = debut;
        while (i < milieu && j < fin) {
            if (t[i] <= t[j]) {
                tampon[k++] = t[i++];
            } else {
                // t[j] est inferieur a tous les elements restants de la moitie gauche
                total += milieu - i;
                tampon[k++] = t[j++];
            }
        }
        while (i < milieu) {
            tampon[k++] = t[i++];
        }
        while (j < fin) {
            tampon[k++] = t[j++];
        }
        System.arraycopy(tampon, debut, t, debut, fin - debut);
        return total;
    }

    /** Longueur de la plus longue sous-suite croissante au sens large (methode des piles). */
    private static int plusLongueSousSuiteCroissante(int[] tableau) {
        int[] sommets = new int[tableau.length];
        int longueur = 0;
        for (int x : tableau) {
            // Premiere pile dont le sommet est strictement superieur a x
            int gauche = 0;
            int droite = longueur;
            while (gauche < droite) {
                int milieu = (gauche + droite) >>> 1;
                if (sommets[milieu] > x) {
                    droite = milieu;
                } else {
                    gauche = milieu + 1;
                }
            }
            sommets[gauche] = x;
            if (gauche == longueur) {
                longueur++;
            }
        }
        return longueur;
    }

    /** @return la taille du tableau analyse. */
    public int getTaille() {
        return taille;
    }

    /** @return le nombre d'inversions (Inv). */
    public long getInversions() {
        return inversions;
    }

    /** @return le nombre de descentes, soit le nombre de sequences croissantes - 1 (Runs). */
    public int getDescentes() {
        return descentes;
    }

    /** @return le nombre minimal d'elements a retirer pour obtenir une suite triee (Rem). */
    public int getRem() {
        return rem;
    }

    /** @return le nombre minimal d'echanges pour trier (Exc). */
    public int getExc() {
        return exc;
    }

    /** @return le nombre d'elements qui ne sont pas a leur place finale (Ham). */
    public int getHam() {
        return ham;
    }

    /** @return la plus grande distance entre un element et sa place finale (Max). */
    public int getDeplacementMax() {
        return deplacementMax;
    }

    /** @return la distance moyenne entre un element et sa place finale. */
    public double getDeplacementMoyen() {
        return deplacementMoyen;
    }

    /** @return la proportion d'inversions, entre 0 (trie) et 1 (trie a l'envers). */
    public double getTauxInversions() {
        return taille < 2 ? 0.0 : inversions / (taille * (taille - 1) / 2.0);
    }

    @Override
    public String toString() {
        return String.format(java.util.Locale.ROOT,
                "Inv=%d (%.4f), Runs=%d, Rem=%d, Exc=%d, Ham=%d, Max=%d",
                inversions, getTauxInversions(), descentes, rem, exc, ham, deplacementMax);
    }
}
