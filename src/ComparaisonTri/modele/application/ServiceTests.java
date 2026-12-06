package ComparaisonTri.modele.application;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.runner.Description;
import org.junit.runner.Request;
import org.junit.runner.Runner;
import org.junit.runner.notification.Failure;
import org.junit.runner.notification.RunListener;
import org.junit.runner.notification.RunNotifier;
import org.junit.runner.notification.StoppedByUserException;

/**
 * Execute les tests unitaires du projet (JUnit 4) et rend compte de chaque test.
 */
public final class ServiceTests {

    /** Ecouteur des tests termines. */
    public interface Ecouteur {
        /**
         * Appele a la fin de chaque test.
         *
         * @param resultat le resultat du test.
         */
        void testTermine(ResultatTest resultat);
    }

    /** Classes de test du projet et libelle presente a l'utilisateur. */
    private static final Map<String, String> CLASSES = new LinkedHashMap<>();

    static {
        CLASSES.put("ComparaisonTri.modele.algosTris.algosTrisTests.TableauInstrumenteTest",
                "Comptage des op\u00e9rations");
        CLASSES.put("ComparaisonTri.modele.algosTris.algosTrisTests.AlgorithmesTriTest",
                "Algorithmes de tri");
        CLASSES.put("ComparaisonTri.modele.generateur.generateurTests.MesuresDesordreTest",
                "Mesures du d\u00e9sordre");
        CLASSES.put("ComparaisonTri.modele.generateur.generateurTests.GenerateurDesordreTest",
                "G\u00e9n\u00e9rateur de tableaux");
        CLASSES.put("ComparaisonTri.modele.application.applicationTests.ModeleApplicationTest",
                "Mod\u00e8le de l'application");
    }

    /**
     * Execute tous les tests.
     *
     * @param ecouteur recoit chaque resultat.
     * @param suivi    avancement et annulation.
     * @return le nombre de tests en echec.
     * @throws TacheAnnulee          si l'utilisateur annule.
     * @throws IllegalStateException si JUnit ou les classes de test sont absents.
     */
    public int executer(final Ecouteur ecouteur, final Suivi suivi) {
        final List<Runner> runners = new ArrayList<>();
        final List<String> groupes = new ArrayList<>();
        int total = 0;
        try {
            for (Map.Entry<String, String> e : CLASSES.entrySet()) {
                Runner runner = Request.aClass(Class.forName(e.getKey())).getRunner();
                runners.add(runner);
                groupes.add(e.getValue());
                total += runner.getDescription().testCount();
            }
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            throw new IllegalStateException("Les tests ne sont pas disponibles dans cette version du programme ("
                    + e.getMessage() + ").");
        }

        final int nombreTotal = total;
        final int[] compteurs = new int[2]; // [0] tests termines, [1] echecs
        for (int k = 0; k < runners.size(); k++) {
            suivi.verifierAnnulation();
            final String groupe = groupes.get(k);
            final RunNotifier notificateur = new RunNotifier();
            notificateur.addListener(new RunListener() {
                private long debut;
                private Failure echec;

                @Override
                public void testStarted(Description description) {
                    debut = System.nanoTime();
                    echec = null;
                    if (suivi.estAnnule()) {
                        notificateur.pleaseStop();
                    }
                    suivi.avancer(compteurs[0], nombreTotal, groupe + " : " + description.getMethodName());
                }

                @Override
                public void testFailure(Failure failure) {
                    echec = failure;
                }

                @Override
                public void testFinished(Description description) {
                    compteurs[0]++;
                    String message = null;
                    if (echec != null) {
                        compteurs[1]++;
                        message = echec.getMessage() != null ? echec.getMessage() : echec.getException().toString();
                    }
                    ecouteur.testTermine(new ResultatTest(groupe, description.getMethodName(), echec == null, message,
                            (System.nanoTime() - debut) / 1e9));
                    suivi.avancer(compteurs[0], nombreTotal, groupe);
                }
            });
            try {
                runners.get(k).run(notificateur);
            } catch (StoppedByUserException e) {
                throw new TacheAnnulee();
            }
        }
        return compteurs[1];
    }
}
