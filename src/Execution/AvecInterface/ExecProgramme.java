package Execution.AvecInterface;

import Execution.ExecProgrammeAbs;

/**
 * Classe principale du programme pour une execution lancee par l'interface graphique (Python).
 * Les parametres sont lus dans {@code Execution/Configuration/parametres.txt}, ecrit par
 * l'interface, sauf s'ils sont passes en ligne de commande.
 *
 * @see ExecProgrammeAbs
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class ExecProgramme extends ExecProgrammeAbs {

    /**
     * Methode principale du programme pour une execution avec interface graphique.
     *
     * @param args Les arguments d'entree du programme (facultatifs).
     */
    public static void main(String[] args) {
        new ExecProgramme().executer(args);
    }
}
