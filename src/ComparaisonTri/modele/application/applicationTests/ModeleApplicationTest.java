package ComparaisonTri.modele.application.applicationTests;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import org.junit.Test;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.application.ConfigurationExperience;
import ComparaisonTri.modele.application.DonneesCampagne;
import ComparaisonTri.modele.application.Mesure;
import ComparaisonTri.modele.application.ModeleResultats;
import ComparaisonTri.modele.application.ParametresTableau;
import ComparaisonTri.modele.application.PlanExperience;
import ComparaisonTri.modele.application.ResultatsComparaison;
import ComparaisonTri.modele.application.ServiceCampagne;
import ComparaisonTri.modele.application.ServiceComparaison;
import ComparaisonTri.modele.application.Suivi;
import ComparaisonTri.modele.application.TacheAnnulee;
import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.RepartitionDesordre;

/**
 * Tests du modele de l'application graphique (parametres, plans d'experience, comparaison,
 * relecture des mesures, attribution des couleurs).
 */
public class ModeleApplicationTest {

    private static ParametresTableau parametres(int taille, int quantite) {
        return new ParametresTableau(taille, quantite, RepartitionDesordre.UNIFORME, FormeDesordre.MELANGE, 7);
    }

    /** Les saisies impossibles sont refusees avec un message. */
    @Test
    public void lesParametresInvalidesSontRefuses() {
        Object[][] invalides = {{0, 10}, {ParametresTableau.TAILLE_MAX + 1, 10}, {100, -1}, {100, 101}};
        for (Object[] v : invalides) {
            try {
                parametres((Integer) v[0], (Integer) v[1]);
                fail("parametres acceptes : " + Arrays.toString(v));
            } catch (IllegalArgumentException e) {
                assertFalse(e.getMessage().isEmpty());
            }
        }
        try {
            new ParametresTableau(10, 10, null, FormeDesordre.MELANGE, 1);
            fail("repartition absente acceptee");
        } catch (IllegalArgumentException e) {
            assertFalse(e.getMessage().isEmpty());
        }
    }

    /** Une meme graine redonne le meme tableau ; des numeros differents donnent des tableaux differents. */
    @Test
    public void laGraineRendLesTableauxReproductibles() {
        ParametresTableau p = parametres(500, 50);
        assertArrayEquals(p.generateur(0).getTableau(), p.generateur(0).getTableau());
        assertFalse(Arrays.equals(p.generateur(0).getTableau(), p.generateur(1).getTableau()));
        assertEquals(500, p.generateur(3).getTableau().length);
    }

    /** Les plans ont le nombre de configurations annonce (152 pour la campagne du rapport). */
    @Test
    public void lesPlansOntLaTailleAttendue() {
        assertEquals(50, ServiceCampagne.construirePlan(PlanExperience.QUANTITE, null).size());
        assertEquals(75, ServiceCampagne.construirePlan(PlanExperience.REPARTITION, null).size());
        assertEquals(27, ServiceCampagne.construirePlan(PlanExperience.TAILLE, null).size());
        assertEquals(152, ServiceCampagne.construirePlan(PlanExperience.COMPLET, null).size());
        assertEquals(15, ServiceCampagne.construirePlan(PlanExperience.RAPIDE, null).size());
        List<ConfigurationExperience> perso = ServiceCampagne.construirePlan(PlanExperience.PERSONNALISEE,
                new ParametresTableau(1234, 0, RepartitionDesordre.FIN, FormeDesordre.LOCAL, 9));
        assertEquals(10, perso.size());
        for (ConfigurationExperience c : perso) {
            assertEquals(1234, c.getTaille());
            assertEquals(RepartitionDesordre.FIN, c.getRepartition());
            assertEquals(FormeDesordre.LOCAL, c.getForme());
        }
    }

    /** La comparaison mesure tous les algorithmes et l'export se relit a l'identique. */
    @Test
    public void laComparaisonSExporteEtSeRelit() throws IOException {
        ResultatsComparaison r = new ServiceComparaison().comparer(parametres(300, 20), 2, false, Suivi.AUCUN);
        assertEquals(CatalogueTris.tous().size(), r.algorithmes().size());
        List<String> classement = r.classement(Mesure.COMPARAISONS);
        for (int i = 1; i < classement.size(); i++) {
            assertTrue(r.valeur(classement.get(i - 1), Mesure.COMPARAISONS)
                    <= r.valeur(classement.get(i), Mesure.COMPARAISONS));
        }
        File f = File.createTempFile("comparaison", ".csv");
        f.deleteOnExit();
        r.exporterCSV(f);
        DonneesCampagne d = DonneesCampagne.charger(f);
        assertEquals(Arrays.asList("comparaison"), d.experiences());
        assertEquals(2 * r.algorithmes().size(), d.nombreMesures());
        Map<String, SortedMap<Double, Double>> series = d.series("comparaison",
                java.util.Collections.<String, String>emptyMap(), Mesure.COMPARAISONS);
        for (String a : r.algorithmes()) {
            assertEquals(r.valeur(a, Mesure.COMPARAISONS), series.get(a).get(20.0), 1e-9);
        }
    }

    /** Un fichier qui n'est pas un fichier de mesures est refuse avec un message clair. */
    @Test
    public void unFichierEtrangerEstRefuse() throws IOException {
        File f = File.createTempFile("etranger", ".csv");
        f.deleteOnExit();
        try (FileWriter w = new FileWriter(f)) {
            w.write("nom,age\nAda,36\n");
        }
        try {
            DonneesCampagne.charger(f);
            fail("fichier etranger accepte");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("colonne"));
        }
    }

    /** Une campagne annulee s'arrete et laisse un fichier lisible (en-tete present). */
    @Test
    public void uneCampagneAnnuleeLaisseUnFichierValide() throws IOException {
        File f = File.createTempFile("campagne", ".csv");
        f.deleteOnExit();
        ServiceCampagne.fichierInformations(f).deleteOnExit();
        final int[] appels = new int[1];
        Suivi annulationRapide = new Suivi() {
            @Override
            public void avancer(int fait, int total, String message) {
                appels[0]++;
            }

            @Override
            public boolean estAnnule() {
                return appels[0] > 25;
            }
        };
        try {
            new ServiceCampagne().executer("rapide", ServiceCampagne.construirePlan(PlanExperience.RAPIDE, null), f, 1,
                    annulationRapide);
            fail("campagne non annulee");
        } catch (TacheAnnulee e) {
            try (BufferedReader r = new BufferedReader(new FileReader(f))) {
                assertEquals(ServiceCampagne.ENTETE_CSV, r.readLine());
            }
        }
    }

    /** La couleur d'une courbe suit l'algorithme : masquer une courbe ne change pas les autres. */
    @Test
    public void lesCouleursSuiventLesAlgorithmes() throws IOException {
        File f = File.createTempFile("couleurs", ".csv");
        f.deleteOnExit();
        new ServiceComparaison().comparer(parametres(200, 10), 1, false, Suivi.AUCUN).exporterCSV(f);
        ModeleResultats m = new ModeleResultats();
        m.setDonnees(DonneesCampagne.charger(f));
        String[] avant = m.getEmplacements();
        int fusion = m.getEmplacement("TriFusion");
        assertTrue(fusion >= 0);
        assertTrue(m.basculer("TriFusion"));
        assertEquals(-1, m.getEmplacement("TriFusion"));
        for (int i = 0; i < avant.length; i++) {
            if (i != fusion && avant[i] != null) {
                assertEquals(i, m.getEmplacement(avant[i]));
            }
        }
        assertTrue(m.basculer("TriABulles"));
        assertEquals(fusion, m.getEmplacement("TriABulles"));
        // au plus SERIES_MAX courbes
        for (String a : CatalogueTris.noms()) {
            if (m.getEmplacement(a) < 0 && m.getEmplacement(null) >= 0) {
                assertTrue(m.basculer(a));
            }
        }
        String autre = null;
        for (String a : CatalogueTris.noms()) {
            if (m.getEmplacement(a) < 0) {
                autre = a;
            }
        }
        assertFalse(m.basculer(autre));
    }
}
