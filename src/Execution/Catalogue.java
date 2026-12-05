package Execution;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.FicheAlgorithme;
import ComparaisonTri.modele.algosTris.Tri;

/**
 * Affiche la liste des algorithmes disponibles (utilise par les scripts et l'interface Python).
 * <ul>
 *   <li>sans argument : tableau lisible avec les proprietes de chaque algorithme ;</li>
 *   <li>{@code --noms} : un identifiant par ligne ;</li>
 *   <li>{@code --markdown} : tableau Markdown (README).</li>
 * </ul>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class Catalogue {

    /**
     * @param args option d'affichage.
     */
    public static void main(String[] args) throws UnsupportedEncodingException {
        String option = args.length > 0 ? args[0] : "";
        // Sortie en UTF-8 (noms accentues), quel que soit l'encodage par defaut de la JVM
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8");

        if (option.equals("--noms")) {
            for (String nom : CatalogueTris.noms()) {
                out.println(nom);
            }
            return;
        }

        if (option.equals("--markdown")) {
            out.println("| Algorithme | Famille | Meilleur cas | Moyenne | Pire cas | Memoire | Stable | Adaptatif |");
            out.println("|---|---|---|---|---|---|---|---|");
            for (Tri tri : CatalogueTris.tous()) {
                FicheAlgorithme f = tri.getFiche();
                out.println("| " + f.getNomAffiche() + " (`" + tri.getNomAlgo() + "`) | " + f.getFamille().getLibelle()
                        + " | " + f.getMeilleurCas() + " | " + f.getCasMoyen() + " | " + f.getPireCas() + " | "
                        + f.getMemoire() + " | " + (f.estStable() ? "oui" : "non") + " | "
                        + (f.estAdaptatif() ? "oui" : "non") + " |");
            }
            return;
        }

        out.println(String.format("%-24s %-22s %-8s %-9s %s", "Identifiant", "Famille", "Stable", "Adaptatif", "Description"));
        for (Tri tri : CatalogueTris.tous()) {
            FicheAlgorithme f = tri.getFiche();
            out.println(String.format("%-24s %-22s %-8s %-9s %s", tri.getNomAlgo(), f.getFamille().getLibelle(),
                    f.estStable() ? "oui" : "non", f.estAdaptatif() ? "oui" : "non", f.getDescription()));
        }
    }
}
