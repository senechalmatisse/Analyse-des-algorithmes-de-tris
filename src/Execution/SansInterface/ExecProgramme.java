package Execution.SansInterface;

import ComparaisonTri.controleur.VerifParams;
import Execution.ExecProgrammeAbs;

/**
 * Classe executable du programme pour une execution sans interface graphique.
 * <p>Usage : {@code generateur taille desordre repartition [graine] [nombreZones]}</p>
 *
 * @see ExecProgrammeAbs
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class ExecProgramme extends ExecProgrammeAbs {

    /**
     * Methode principale du programme pour une execution sans interface graphique.
     *
     * @param args Les arguments d'entree du programme.
     */
    public static void main(String[] args) {
        if (!VerifParams.parametresValides(args)) {
            System.err.println("Erreur : parametres invalides.");
            System.err.println("Usage : generateur taille desordre repartition [graine] [nombreZones]");
            System.exit(1);
        }

        new ExecProgramme().executer(args);
    }
}
