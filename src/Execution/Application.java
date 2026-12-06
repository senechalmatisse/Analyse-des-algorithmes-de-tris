package Execution;

import java.awt.GraphicsEnvironment;
import java.io.PrintWriter;
import java.io.StringWriter;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import ComparaisonTri.controleur.application.ControleurApplication;
import ComparaisonTri.modele.application.CheminsProjet;
import ComparaisonTri.vue.application.Theme;

/**
 * Point d'entree de l'application graphique (fichier {@code AnalyseDesTris.jar}, script
 * {@code runApplication.sh} ou lanceurs a double-cliquer).
 * <p>Architecture MVC-R : modeles dans {@code ComparaisonTri.modele.application}, vues dans
 * {@code ComparaisonTri.vue.application}, controleurs dans {@code ComparaisonTri.controleur.application}
 * et navigation dans {@code ComparaisonTri.routeur}.</p>
 */
public final class Application {

    private Application() {
    }

    /**
     * Lance l'application.
     *
     * @param args ignores.
     */
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Cette application a besoin d'un \u00e9cran. Sans interface graphique, utilisez les scripts "
                    + "runSansInterface.sh et runExperimentation.sh.");
            System.exit(1);
        }
        Thread.setDefaultUncaughtExceptionHandler((fil, erreur) -> {
            erreur.printStackTrace();
            StringWriter trace = new StringWriter();
            erreur.printStackTrace(new PrintWriter(trace));
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Une erreur inattendue s'est produite :\n" + erreur + "\n\nL'application peut continuer, mais "
                            + "signalez ce probl\u00e8me si possible.", "Erreur inattendue", JOptionPane.ERROR_MESSAGE));
        });
        SwingUtilities.invokeLater(() -> {
            Theme.installer();
            new ControleurApplication(CheminsProjet.detecter(Application.class)).afficher();
        });
    }
}
