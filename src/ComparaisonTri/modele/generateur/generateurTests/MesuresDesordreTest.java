package ComparaisonTri.modele.generateur.generateurTests;

import static org.junit.Assert.assertEquals;

import java.util.Random;

import org.junit.Test;

import ComparaisonTri.modele.generateur.MesuresDesordre;

/**
 * Tests des mesures de desordre sur des exemples calcules a la main.
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class MesuresDesordreTest {

    @Test
    public void tableauTrie() {
        MesuresDesordre m = MesuresDesordre.calculer(new int[]{0, 1, 2, 3, 4});
        assertEquals(0, m.getInversions());
        assertEquals(0, m.getDescentes());
        assertEquals(0, m.getRem());
        assertEquals(0, m.getExc());
        assertEquals(0, m.getHam());
        assertEquals(0, m.getDeplacementMax());
        assertEquals(0.0, m.getTauxInversions(), 1e-12);
    }

    @Test
    public void tableauInverse() {
        MesuresDesordre m = MesuresDesordre.calculer(new int[]{9, 8, 7, 6, 5, 4, 3, 2, 1, 0});
        assertEquals(45, m.getInversions());
        assertEquals(9, m.getDescentes());
        assertEquals(9, m.getRem());
        assertEquals(5, m.getExc());
        assertEquals(10, m.getHam());
        assertEquals(9, m.getDeplacementMax());
        assertEquals(1.0, m.getTauxInversions(), 1e-12);
    }

    @Test
    public void petitExemple() {
        // [2, 0, 1, 4, 3] : inversions (2,0) (2,1) (4,3) ; cycles (0 2 1) (3 4)
        MesuresDesordre m = MesuresDesordre.calculer(new int[]{2, 0, 1, 4, 3});
        assertEquals(3, m.getInversions());
        assertEquals(2, m.getDescentes());
        assertEquals(2, m.getRem());
        assertEquals(3, m.getExc());
        assertEquals(5, m.getHam());
        assertEquals(2, m.getDeplacementMax());
    }

    @Test
    public void doublons() {
        MesuresDesordre m = MesuresDesordre.calculer(new int[]{1, 1, 1, 0});
        assertEquals(3, m.getInversions());
        assertEquals(1, m.getDescentes());
        assertEquals(1, m.getRem());
        assertEquals(0, MesuresDesordre.calculer(new int[]{5, 5, 5}).getInversions());
    }

    @Test
    public void inversionsCommeLaMethodeNaive() {
        Random r = new Random(1);
        for (int essai = 0; essai < 50; essai++) {
            int n = r.nextInt(300);
            int[] t = new int[n];
            for (int i = 0; i < n; i++) {
                t[i] = r.nextInt(50) - 25;
            }
            long naif = 0;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    if (t[i] > t[j]) {
                        naif++;
                    }
                }
            }
            assertEquals(naif, MesuresDesordre.calculer(t).getInversions());
        }
    }

    @Test
    public void tableauVide() {
        MesuresDesordre m = MesuresDesordre.calculer(new int[0]);
        assertEquals(0, m.getInversions());
        assertEquals(0.0, m.getTauxInversions(), 1e-12);
    }
}
