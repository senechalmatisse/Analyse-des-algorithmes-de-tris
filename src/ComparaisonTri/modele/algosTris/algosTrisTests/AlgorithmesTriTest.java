package ComparaisonTri.modele.algosTris.algosTrisTests;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.Test;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.TimSort;
import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.GenerateurDesordre;
import ComparaisonTri.modele.generateur.MesuresDesordre;
import ComparaisonTri.modele.generateur.RepartitionDesordre;
import ComparaisonTri.modele.instrumentation.Compteurs;
import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tests de tous les algorithmes du catalogue : correction, stabilite, compteurs.
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class AlgorithmesTriTest {

    private static final long GRAINE = 20240329L;

    // ------------------------------------------------------------------ outils

    private static int[] aleatoire(Random r, int n, int borne) {
        int[] t = new int[n];
        for (int i = 0; i < n; i++) {
            t[i] = r.nextInt(borne);
        }
        return t;
    }

    private static void verifierTri(Tri tri, int[] entree, String contexte) {
        TableauInstrumente t = new TableauInstrumente(entree);
        tri.trier(t);
        int[] attendu = entree.clone();
        Arrays.sort(attendu);
        assertArrayEquals(tri.getNomAlgo() + " : " + contexte, attendu, t.versTableau());
    }

    private static long inversions(int[] t) {
        long total = 0;
        for (int i = 0; i < t.length; i++) {
            for (int j = i + 1; j < t.length; j++) {
                if (t[i] > t[j]) {
                    total++;
                }
            }
        }
        return total;
    }

    private static Compteurs compter(Tri tri, int[] entree) {
        TableauInstrumente t = new TableauInstrumente(entree);
        tri.trier(t);
        assertTrue(tri.getNomAlgo() + " doit trier", t.estTrie());
        return tri.getDerniersCompteurs();
    }

    // ------------------------------------------------------------------ correction

    @Test
    public void casLimites() {
        int[][] cas = {{}, {42}, {2, 1}, {1, 2}, {1, 1}, {3, 1, 2}, {2, 3, 1}, {1, 3, 2}, {5, 5, 1, 5}, {0, -1, -2, -3}};
        for (Tri tri : CatalogueTris.tous()) {
            for (int[] entree : cas) {
                verifierTri(tri, entree, Arrays.toString(entree));
            }
        }
    }

    @Test
    public void tableauxAleatoiresAvecDoublons() {
        Random r = new Random(GRAINE);
        int[] tailles = {3, 4, 5, 7, 8, 15, 16, 17, 31, 32, 33, 63, 64, 65, 100, 128, 255, 256, 257, 1000, 2500};
        for (Tri tri : CatalogueTris.tous()) {
            for (int n : tailles) {
                for (int essai = 0; essai < 3; essai++) {
                    verifierTri(tri, aleatoire(r, n, n), "aleatoire n=" + n);
                    verifierTri(tri, aleatoire(r, n, 4), "peu de valeurs distinctes n=" + n);
                }
            }
        }
    }

    @Test
    public void tableauxStructures() {
        int n = 1500;
        List<int[]> entrees = new ArrayList<>();
        List<String> noms = new ArrayList<>();
        int[] trie = new int[n];
        int[] inverse = new int[n];
        int[] egaux = new int[n];
        int[] orgue = new int[n];
        int[] scie = new int[n];
        int[] negatifs = new int[n];
        Random r = new Random(GRAINE);
        for (int i = 0; i < n; i++) {
            trie[i] = i;
            inverse[i] = n - i;
            egaux[i] = 7;
            orgue[i] = i < n / 2 ? i : n - i;
            scie[i] = i % 37;
            negatifs[i] = r.nextInt(2_000_001) - 1_000_000;
        }
        entrees.addAll(Arrays.asList(trie, inverse, egaux, orgue, scie, negatifs));
        noms.addAll(Arrays.asList("trie", "inverse", "tous egaux", "tuyau d'orgue", "dents de scie", "negatifs"));

        for (Tri tri : CatalogueTris.tous()) {
            for (int k = 0; k < entrees.size(); k++) {
                verifierTri(tri, entrees.get(k), noms.get(k));
            }
        }
    }

    @Test
    public void valeursExtremesPourLesTrisComparatifs() {
        int[] extremes = {Integer.MAX_VALUE, 0, Integer.MIN_VALUE, -1, 1, Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (Tri tri : CatalogueTris.tous()) {
            if (tri.getNomAlgo().equals("PigeonholeSort")) {
                continue; // etendue de 2^32 valeurs : un casier par valeur est impossible
            }
            verifierTri(tri, extremes, "valeurs extremes");
        }
    }

    @Test
    public void tableauxDuGenerateur() {
        for (Tri tri : CatalogueTris.tous()) {
            for (FormeDesordre forme : FormeDesordre.values()) {
                for (RepartitionDesordre repartition : RepartitionDesordre.values()) {
                    for (int quantite : new int[]{0, 3, 30, 100}) {
                        GenerateurDesordre g = new GenerateurDesordre(700, quantite, repartition, forme, GRAINE);
                        g.generer();
                        verifierTri(tri, g.getTableau(), g.toString());
                    }
                }
            }
        }
    }

    @Test
    public void laListeDOrigineNestPasModifiee() {
        for (Tri tri : CatalogueTris.tous()) {
            List<Integer> liste = Arrays.asList(3, 1, 4, 1, 5, 9, 2, 6, 5, 3, 5);
            List<Integer> copie = new ArrayList<>(liste);
            List<Integer> resultat = tri.trier(liste);
            assertEquals(tri.getNomAlgo(), copie, liste);
            assertEquals(tri.getNomAlgo(), Arrays.asList(1, 1, 2, 3, 3, 4, 5, 5, 5, 6, 9), resultat);
        }
    }

    // ------------------------------------------------------------------ stabilite

    /** Valeur = cle (bits de poids fort) + indice d'origine (16 bits de poids faible). */
    private static int[] entreeStabilite(Random r, int n, int nombreCles) {
        int[] t = new int[n];
        for (int i = 0; i < n; i++) {
            t[i] = (r.nextInt(nombreCles) << 16) | i;
        }
        return t;
    }

    private static boolean ordreDesEgauxConserve(int[] resultat) {
        for (int i = 1; i < resultat.length; i++) {
            int clePrecedente = resultat[i - 1] >> 16;
            int cle = resultat[i] >> 16;
            if (clePrecedente > cle) {
                return false;
            }
            if (clePrecedente == cle && (resultat[i - 1] & 0xFFFF) > (resultat[i] & 0xFFFF)) {
                return false;
            }
        }
        return true;
    }

    @Test
    public void lesTrisStablesConserventLOrdreDesElementsEgaux() {
        Random r = new Random(GRAINE);
        for (Tri tri : CatalogueTris.tous()) {
            if (!tri.getFiche().estStable()) {
                continue;
            }
            for (int n : new int[]{10, 100, 1000, 5000}) {
                for (int nombreCles : new int[]{2, 10, 200}) {
                    TableauInstrumente t = new TableauInstrumente(entreeStabilite(r, n, nombreCles), 16);
                    tri.trier(t);
                    assertTrue(tri.getNomAlgo() + " devrait etre stable (n=" + n + ")", ordreDesEgauxConserve(t.versTableau()));
                }
            }
        }
    }

    @Test
    public void lesTrisDeclaresInstablesLeSontEffectivement() {
        Random r = new Random(GRAINE);
        for (Tri tri : CatalogueTris.tous()) {
            if (tri.getFiche().estStable()) {
                continue;
            }
            boolean instabiliteObservee = false;
            for (int essai = 0; essai < 5 && !instabiliteObservee; essai++) {
                TableauInstrumente t = new TableauInstrumente(entreeStabilite(r, 3000, 5), 16);
                tri.trier(t);
                assertTrue(tri.getNomAlgo(), t.estTrie());
                instabiliteObservee = !ordreDesEgauxConserve(t.versTableau());
            }
            assertTrue(tri.getNomAlgo() + " est declare instable mais semble stable", instabiliteObservee);
        }
    }

    // ------------------------------------------------------------------ compteurs

    @Test
    public void timsortFaitExactementLesComparaisonsDuJdk() {
        Random r = new Random(GRAINE);
        for (int essai = 0; essai < 200; essai++) {
            int n = 1 + r.nextInt(essai < 100 ? 200 : 30_000);
            int[] valeurs = new int[n];
            for (int i = 0; i < n; i++) {
                switch (essai % 4) {
                    case 0:
                        valeurs[i] = r.nextInt();
                        break;
                    case 1:
                        valeurs[i] = r.nextInt(8);
                        break;
                    case 2:
                        valeurs[i] = r.nextInt(30) == 0 ? r.nextInt(n) : i;
                        break;
                    default:
                        valeurs[i] = (i / 50) % 2 == 0 ? i : n - i;
                        break;
                }
            }
            Integer[] objets = new Integer[n];
            for (int i = 0; i < n; i++) {
                objets[i] = valeurs[i];
            }
            final long[] comparaisonsJdk = {0};
            Arrays.sort(objets, new Comparator<Integer>() {
                @Override
                public int compare(Integer a, Integer b) {
                    comparaisonsJdk[0]++;
                    return Integer.compare(a, b);
                }
            });

            TimSort timsort = new TimSort();
            timsort.trier(new TableauInstrumente(valeurs));
            assertEquals("n=" + n + ", essai " + essai, comparaisonsJdk[0], timsort.getNombreComparaisons());
        }
    }

    @Test
    public void identitesDeComptageSurUnePermutationAleatoire() {
        int n = 600;
        Random r = new Random(GRAINE);
        int[] p = new int[n];
        for (int i = 0; i < n; i++) {
            p[i] = i;
        }
        for (int i = n - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int x = p[i];
            p[i] = p[j];
            p[j] = x;
        }
        long inv = inversions(p);
        MesuresDesordre m = MesuresDesordre.calculer(p);
        assertEquals(inv, m.getInversions());

        // Tris par echanges de voisins : exactement une permutation par inversion (2 ecritures chacune)
        for (String nom : new String[]{"TriABulles", "TriCocktail", "TriPairImpair", "TriGnome"}) {
            assertEquals(nom, 2 * inv, compter(CatalogueTris.creer(nom), p).getEcritures());
        }

        // Tri par insertion : un decalage par inversion, entre I et I + n - 1 comparaisons
        Compteurs insertion = compter(CatalogueTris.creer("TriParInsertion"), p);
        assertTrue(insertion.getComparaisons() >= inv && insertion.getComparaisons() <= inv + n - 1);
        assertTrue(insertion.getEcritures() >= inv && insertion.getEcritures() <= inv + n - 1);

        // Tri par selection : toujours n(n-1)/2 comparaisons
        assertEquals((long) n * (n - 1) / 2, compter(CatalogueTris.creer("TriParSelection"), p).getComparaisons());

        // Tri par cycles : chaque element mal place est ecrit exactement une fois
        assertEquals(m.getHam(), compter(CatalogueTris.creer("TriCycle"), p).getEcritures());

        // Tris par distribution
        assertEquals(0, compter(CatalogueTris.creer("TriRadixLSD"), p).getComparaisons());
        assertTrue(compter(CatalogueTris.creer("PigeonholeSort"), p).getComparaisons() <= 2L * (n - 1));
    }

    @Test
    public void lesTrisAdaptatifsSontLineairesSurUnTableauTrie() {
        int n = 4000;
        int[] trie = new int[n];
        for (int i = 0; i < n; i++) {
            trie[i] = i;
        }
        for (String nom : new String[]{"TriABulles", "TriCocktail", "TriGnome", "TriParInsertion", "TriFusionNaturel", "TimSort"}) {
            assertEquals(nom, n - 1, compter(CatalogueTris.creer(nom), trie).getComparaisons());
            assertEquals(nom, 0, compter(CatalogueTris.creer(nom), trie).getEcritures());
        }
        // Smoothsort : lineaire (quelques comparaisons par element)
        assertTrue(compter(CatalogueTris.creer("SmoothSort"), trie).getComparaisons() < 3L * n);
        // Timsort retourne une sequence strictement decroissante : lineaire aussi sur un tableau inverse
        int[] inverse = new int[n];
        for (int i = 0; i < n; i++) {
            inverse[i] = n - i;
        }
        assertEquals(n - 1, compter(CatalogueTris.creer("TimSort"), inverse).getComparaisons());
        // ... alors que le tri par tas, lui, n'est pas adaptatif
        assertTrue(compter(CatalogueTris.creer("TriParTas"), trie).getComparaisons() > 10L * n);
    }

    @Test
    public void quicksortPivotDernierDevientQuadratiqueSurUnTableauTrie() {
        int n = 2000;
        int[] trie = new int[n];
        for (int i = 0; i < n; i++) {
            trie[i] = i;
        }
        assertEquals((long) n * (n - 1) / 2, compter(CatalogueTris.creer("Quicksort"), trie).getComparaisons());
        assertTrue(compter(CatalogueTris.creer("QuicksortMedianeDe3"), trie).getComparaisons() < 20L * n);
    }

    // ------------------------------------------------------------------ catalogue

    @Test
    public void catalogueCompletEtNomsUniques() {
        List<Tri> tris = CatalogueTris.tous();
        assertTrue("au moins 10 algorithmes", tris.size() >= 10);
        Set<String> noms = new HashSet<>();
        for (Tri tri : tris) {
            assertTrue("nom en double : " + tri.getNomAlgo(), noms.add(tri.getNomAlgo()));
            assertEquals(tri.getNomAlgo(), CatalogueTris.creer(tri.getNomAlgo().toLowerCase()).getNomAlgo());
            assertEquals(tri.getNomAlgo(), CatalogueTris.creer(tri.getFiche().getNomAffiche()).getNomAlgo());
            assertFalse(tri.getFiche().getDescription().isEmpty());
        }
        assertEquals("TriABulles", CatalogueTris.creer("Tri \u00e0 bulles").getNomAlgo());
    }

    @Test(expected = IllegalArgumentException.class)
    public void unAlgorithmeInconnuEstRefuse() {
        CatalogueTris.creer("BogoSort");
    }
}
