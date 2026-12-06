package Execution;

import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

import ComparaisonTri.modele.algosTris.algosTrisTests.AlgorithmesTriTest;
import ComparaisonTri.modele.algosTris.algosTrisTests.TableauInstrumenteTest;
import ComparaisonTri.modele.application.applicationTests.ModeleApplicationTest;
import ComparaisonTri.modele.generateur.generateurTests.GenerateurDesordreTest;
import ComparaisonTri.modele.generateur.generateurTests.MesuresDesordreTest;

/**
 * Lance tous les tests JUnit du projet et affiche un bilan.
 * Le code de retour vaut 0 si tous les tests passent, 1 sinon.
 */
public class ExecTest {

    /**
     * @param args inutilises.
     */
    public static void main(String[] args) {
        Class<?>[] classes = {
            TableauInstrumenteTest.class,
            AlgorithmesTriTest.class,
            MesuresDesordreTest.class,
            GenerateurDesordreTest.class,
            ModeleApplicationTest.class
        };

        boolean succes = true;
        for (Class<?> classe : classes) {
            Result resultat = JUnitCore.runClasses(classe);
            System.out.println(String.format("%-26s %3d tests, %d echec(s), %.1f s", classe.getSimpleName(),
                    resultat.getRunCount(), resultat.getFailureCount(), resultat.getRunTime() / 1000.0));
            for (Failure echec : resultat.getFailures()) {
                System.out.println("   ECHEC " + echec.getTestHeader() + " : " + echec.getMessage());
            }
            succes &= resultat.wasSuccessful();
        }

        System.out.println(succes ? "Tous les tests passent." : "Des tests echouent.");
        System.exit(succes ? 0 : 1);
    }
}
