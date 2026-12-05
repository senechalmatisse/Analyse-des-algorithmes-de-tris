package ComparaisonTri.modele.generateur.generateurTests;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

import ComparaisonTri.controleur.VerifParams;
import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.generateur.GenerateurDesordre;
import ComparaisonTri.modele.generateur.GenerateurImpl;
import ComparaisonTri.modele.generateur.MesuresDesordre;
import ComparaisonTri.modele.generateur.RepartitionDesordre;
import ComparaisonTri.modele.generateur.intervalle.generateurDecroissant.GenerateurDesordreIntervalleDec;
import ComparaisonTri.modele.generateur.intervalles.generateurMelange.GenerateurDesordreIntervallesMel;

/**
 * Tests du generateur de desordre : permutation, quantite, repartition, reproductibilite.
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class GenerateurDesordreTest {

    private static Generateur generer(int n, int quantite, RepartitionDesordre r, FormeDesordre f, long graine) {
        Generateur g = new GenerateurDesordre(n, quantite, r, f, graine);
        g.generer();
        return g;
    }

    private static boolean estPermutation(int[] t) {
        int[] copie = t.clone();
        Arrays.sort(copie);
        for (int i = 0; i < copie.length; i++) {
            if (copie[i] != i) {
                return false;
            }
        }
        return true;
    }

    @Test
    public void toujoursUnePermutationDe0aNMoins1() {
        for (FormeDesordre f : FormeDesordre.values()) {
            for (RepartitionDesordre r : RepartitionDesordre.values()) {
                for (int n : new int[]{1, 2, 3, 10, 101, 5000}) {
                    for (int q : new int[]{0, 1, 33, 50, 99, 100}) {
                        Generateur g = generer(n, q, r, f, 7);
                        assertEquals(n, g.getTableau().length);
                        assertTrue(g.toString(), estPermutation(g.getTableau()));
                    }
                }
            }
        }
    }

    @Test
    public void sansDesordreLeTableauEstTrie() {
        for (FormeDesordre f : FormeDesordre.values()) {
            for (RepartitionDesordre r : RepartitionDesordre.values()) {
                MesuresDesordre m = generer(1000, 0, r, f, 3).getMesures();
                assertEquals(0, m.getInversions());
                assertEquals(0, m.getHam());
            }
        }
    }

    @Test
    public void laQuantiteCorrespondAuNombreDElementsDeplaces() {
        int n = 10_000;
        for (RepartitionDesordre r : RepartitionDesordre.values()) {
            for (int q : new int[]{1, 10, 37, 100}) {
                int k = n * q / 100;
                assertEquals("melange " + r + " " + q, k, generer(n, q, r, FormeDesordre.MELANGE, 1).getMesures().getHam());
                int hamLocal = generer(n, q, r, FormeDesordre.LOCAL, 1).getMesures().getHam();
                assertTrue("local " + r + " " + q + " : " + hamLocal, hamLocal == k || hamLocal == k + 1);
                int hamDec = generer(n, q, r, FormeDesordre.DECROISSANT, 1).getMesures().getHam();
                assertTrue("decroissant " + r + " " + q, hamDec == k || hamDec == k - 1);
                assertEquals("alterne " + r + " " + q, k - (k % 2), generer(n, q, r, FormeDesordre.ALTERNE, 1).getMesures().getHam());
                // Forme "exterieur" : retirer les k elements etrangers suffit a obtenir une suite triee
                assertTrue("exterieur " + r + " " + q, generer(n, q, r, FormeDesordre.EXTERIEUR, 1).getMesures().getRem() <= k);
            }
        }
    }

    @Test
    public void leDesordreResteDansLIntervalleDemande() {
        int n = 1000;
        int k = 200;
        int[][] bornes = {{0, k}, {(n - k) / 2, (n - k) / 2 + k}, {n - k, n}};
        RepartitionDesordre[] repartitions = {RepartitionDesordre.DEBUT, RepartitionDesordre.MILIEU, RepartitionDesordre.FIN};
        for (FormeDesordre f : new FormeDesordre[]{FormeDesordre.MELANGE, FormeDesordre.DECROISSANT, FormeDesordre.ALTERNE, FormeDesordre.LOCAL}) {
            for (int z = 0; z < 3; z++) {
                int[] t = generer(n, 20, repartitions[z], f, 5).getTableau();
                for (int i = 0; i < n; i++) {
                    boolean dansIntervalle = i >= bornes[z][0] && i < bornes[z][1];
                    if (!dansIntervalle) {
                        assertEquals(f + " " + repartitions[z] + " position " + i, i, t[i]);
                    }
                }
            }
        }
    }

    @Test
    public void laFormeLocaleNeDeplaceLesElementsQueDeQuelquesPlaces() {
        for (RepartitionDesordre r : RepartitionDesordre.values()) {
            for (int q : new int[]{1, 5, 30, 100}) {
                MesuresDesordre m = generer(10_000, q, r, FormeDesordre.LOCAL, 9).getMesures();
                assertTrue(r + " " + q + " : " + m, m.getDeplacementMax() < 2 * GenerateurImpl.TAILLE_GROUPE_LOCAL);
            }
        }
        assertEquals(10_000, generer(10_000, 100, RepartitionDesordre.UNIFORME, FormeDesordre.LOCAL, 9).getMesures().getHam());
    }

    @Test
    public void laPositionDesElementsEtrangersChangeLeDesordre() {
        MesuresDesordre debut = generer(10_000, 10, RepartitionDesordre.DEBUT, FormeDesordre.EXTERIEUR, 4).getMesures();
        MesuresDesordre milieu = generer(10_000, 10, RepartitionDesordre.MILIEU, FormeDesordre.EXTERIEUR, 4).getMesures();
        assertTrue(debut.getInversions() > milieu.getInversions());
    }

    @Test
    public void memeGraineMemeTableau() {
        for (FormeDesordre f : FormeDesordre.values()) {
            int[] a = generer(2000, 40, RepartitionDesordre.UNIFORME, f, 123).getTableau();
            int[] b = generer(2000, 40, RepartitionDesordre.UNIFORME, f, 123).getTableau();
            int[] c = generer(2000, 40, RepartitionDesordre.UNIFORME, f, 124).getTableau();
            assertArrayEquals(a, b);
            assertFalse(Arrays.equals(a, c));
        }
    }

    @Test
    public void lesAnciensNomsDeGenerateursFonctionnent() {
        String[] noms = {"desordreintervalledec", "desordreintervallemel", "desordreintervallealt",
            "desordreintervallesdec", "desordreintervallesmel", "desordreintervallesalt"};
        for (String nom : noms) {
            Generateur g = VerifParams.creerGenerateur(new String[]{nom, "1000", "30", "milieu", "1"});
            assertTrue(nom, estPermutation(g.getTableau()));
            assertEquals(1000, g.getTaille());
            assertEquals(30, g.getDesordre());
        }
        Generateur dec = new GenerateurDesordreIntervalleDec(10, 50, "debut", 1);
        dec.generer();
        assertArrayEquals(new int[]{4, 3, 2, 1, 0, 5, 6, 7, 8, 9}, dec.getTableau());
        assertEquals("DesordreIntervalleDec", dec.getNomGen());

        Generateur zones = new GenerateurDesordreIntervallesMel(1000, 20, 2L, 4);
        zones.generer();
        assertEquals("zones", zones.getRepartition());
        assertEquals(200, zones.getMesures().getHam());
    }

    @Test
    public void lesNouveauxNomsSontAcceptes() {
        Generateur g = VerifParams.creerGenerateur(new String[]{"melange", "500", "10", "Uniforme", "8"});
        assertEquals("mel", g.getForme());
        assertEquals("uniforme", g.getRepartition());
        assertEquals(8L, g.getGraine());
        assertEquals("ext", VerifParams.creerGenerateur(new String[]{"ext", "500", "10", "fin"}).getForme());
    }

    @Test(expected = IllegalArgumentException.class)
    public void unPourcentageInvalideEstRefuse() {
        VerifParams.creerGenerateur(new String[]{"mel", "100", "120", "debut"});
    }

    @Test(expected = IllegalArgumentException.class)
    public void uneRepartitionInvalideEstRefusee() {
        VerifParams.creerGenerateur(new String[]{"mel", "100", "20", "gauche"});
    }

    @Test(expected = IllegalArgumentException.class)
    public void unIntervalleUniqueNeSeRepartitPasUniformement() {
        VerifParams.creerGenerateur(new String[]{"desordreintervalledec", "100", "20", "uniforme"});
    }

    @Test(expected = IllegalArgumentException.class)
    public void uneTailleNulleEstRefusee() {
        VerifParams.creerGenerateur(new String[]{"mel", "0", "20", "debut"});
    }
}
