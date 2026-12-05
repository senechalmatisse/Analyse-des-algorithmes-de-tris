package ComparaisonTri.modele.algosTris;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Liste centralisee de tous les algorithmes de tri disponibles.
 * <p>
 * Auparavant, la liste etait recopiee dans six fichiers (Java, Python et shell) ; il suffit
 * desormais d'ajouter un algorithme ici pour qu'il soit teste, mesure et visualisable.
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public final class CatalogueTris {

    private CatalogueTris() {
    }

    /**
     * Cree une nouvelle instance de chaque algorithme, groupes par famille.
     *
     * @return la liste (non modifiable) des algorithmes.
     */
    public static List<Tri> tous() {
        return Collections.unmodifiableList(Arrays.<Tri>asList(
                // Echanges
                new TriABulles(),
                new TriCocktail(),
                new TriPairImpair(),
                new TriGnome(),
                new TriAPeigne(),
                // Selection
                new TriParSelection(),
                new TriCycle(),
                new TriParTas(),
                new SmoothSort(),
                // Insertion
                new TriParInsertion(),
                new TriParInsertionBinaire(),
                new TriDeShell(),
                // Fusion
                new TriFusion(),
                new TriFusionNaturel(),
                new TimSort(),
                // Partition
                new Quicksort(),
                new QuicksortMedianeDe3(),
                new Introsort(),
                // Distribution
                new PigeonholeSort(),
                new TriRadixLSD()
        ));
    }

    /**
     * @return les identifiants de tous les algorithmes.
     */
    public static List<String> noms() {
        List<String> noms = new ArrayList<>();
        for (Tri tri : tous()) {
            noms.add(tri.getNomAlgo());
        }
        return noms;
    }

    /**
     * Cree un algorithme a partir de son nom (casse, espaces et accents ignores).
     *
     * @param nom identifiant ("TriFusion", "trifusion") ou nom affiche ("Tri fusion").
     * @return une nouvelle instance de l'algorithme.
     * @throws IllegalArgumentException si le nom est inconnu.
     */
    public static Tri creer(String nom) {
        String cle = normaliser(nom);
        for (Tri tri : tous()) {
            if (normaliser(tri.getNomAlgo()).equals(cle) || normaliser(tri.getFiche().getNomAffiche()).equals(cle)) {
                return tri;
            }
        }
        throw new IllegalArgumentException("Algorithme inconnu : " + nom + ". Algorithmes disponibles : " + noms());
    }

    /**
     * Normalise un nom : minuscules, sans accents, sans espaces ni ponctuation.
     *
     * @param texte le texte a normaliser.
     * @return le texte normalise.
     */
    public static String normaliser(String texte) {
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
