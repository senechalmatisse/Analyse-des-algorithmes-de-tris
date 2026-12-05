package ComparaisonTri.modele.algosTris.algosTrisTests;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import ComparaisonTri.modele.instrumentation.Compteurs;
import ComparaisonTri.modele.instrumentation.Observateur;
import ComparaisonTri.modele.instrumentation.TableauInstrumente;
import ComparaisonTri.modele.instrumentation.TraceOperations;

/**
 * Tests du tableau instrumente : chaque operation doit etre comptee exactement une fois.
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class TableauInstrumenteTest {

    @Test
    public void lesOperationsSontCompteesExactement() {
        TableauInstrumente t = new TableauInstrumente(new int[]{5, 3, 8});
        Compteurs c = t.getCompteurs();

        assertEquals(3, t.lire(1));
        t.ecrire(0, 4);
        t.echanger(0, 2);
        assertTrue(t.comparer(0, 1) > 0);            // 8 > 3
        assertTrue(t.comparerAvec(1, 10) < 0);       // 3 < 10
        assertEquals(0, t.comparerValeurs(7, 7));

        assertEquals(3, c.getComparaisons());
        assertEquals(1 + 2 + 2 + 1, c.getLectures());
        assertEquals(1 + 2, c.getEcritures());
        assertEquals(0, c.getAccesAuxiliaires());
        assertArrayEquals(new int[]{8, 3, 4}, t.versTableau());
    }

    @Test
    public void lesAccesAuxiliairesSontComptesAPart() {
        TableauInstrumente t = new TableauInstrumente(new int[]{1, 2, 3, 4});
        TableauInstrumente aux = t.creerAuxiliaire(4);
        TableauInstrumente.copier(t, 0, aux, 0, 4);

        Compteurs c = t.getCompteurs();
        assertEquals(4, c.getLectures());
        assertEquals(0, c.getEcritures());
        assertEquals(4, c.getEcrituresAuxiliaires());
        assertEquals(0, c.getLecturesAuxiliaires());
        assertTrue(aux.estAuxiliaire());
        assertFalse(t.estAuxiliaire());
    }

    @Test
    public void laCopieGereLeRecouvrementCommeArraycopy() {
        int[] attenduDroite = {1, 1, 2, 3, 4, 6};
        TableauInstrumente t = new TableauInstrumente(new int[]{1, 2, 3, 4, 5, 6});
        TableauInstrumente.copier(t, 0, t, 1, 4);
        assertArrayEquals(attenduDroite, t.versTableau());

        int[] attenduGauche = {2, 3, 4, 5, 5, 6};
        TableauInstrumente u = new TableauInstrumente(new int[]{1, 2, 3, 4, 5, 6});
        TableauInstrumente.copier(u, 1, u, 0, 4);
        assertArrayEquals(attenduGauche, u.versTableau());
    }

    @Test
    public void laCleDeComparaisonIgnoreLesBitsDePoidsFaible() {
        TableauInstrumente t = new TableauInstrumente(new int[]{(2 << 8) | 7, (2 << 8) | 1}, 8);
        assertEquals(0, t.comparer(0, 1));
        assertTrue(t.estTrie());
    }

    @Test
    public void laTraceEnregistreLesOperations() {
        TableauInstrumente t = new TableauInstrumente(new int[]{2, 1});
        TraceOperations trace = new TraceOperations();
        t.setObservateur(trace);

        t.comparer(0, 1);
        t.echanger(0, 1);
        t.ecrire(1, 9);

        assertEquals(5, trace.taille());
        assertEquals(Observateur.LECTURE, trace.type(0));
        assertEquals(Observateur.LECTURE, trace.type(1));
        assertEquals(Observateur.COMPARAISON, trace.type(2));
        assertEquals(Observateur.ECHANGE, trace.type(3));
        assertEquals(Observateur.ECRITURE, trace.type(4));
        assertEquals(1, trace.a(4));
        assertEquals(2, trace.b(4)); // ancienne valeur
        assertEquals(9, trace.c(4)); // nouvelle valeur
    }

    @Test
    public void laTraceEstTronqueeAuDelaDeSaCapacite() {
        TableauInstrumente t = new TableauInstrumente(new int[]{1, 2, 3});
        TraceOperations trace = new TraceOperations(2);
        t.setObservateur(trace);
        t.lire(0);
        t.lire(1);
        t.lire(2);
        assertEquals(2, trace.taille());
        assertTrue(trace.estTronquee());
    }
}
