package ComparaisonTri.modele.application;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Mesures d'une campagne, lues dans un fichier CSV produit par {@link ServiceCampagne} (ou par la
 * comparaison, au meme format), et agregees pour tracer des courbes.
 * <p>Chaque courbe montre une mesure d'un algorithme en fonction de la quantite de desordre
 * (ou de la taille pour l'experience {@code taille}) ; les autres dimensions sont fixees par des
 * filtres. Les tableaux de meme configuration (graines) sont agreges : mediane pour le temps,
 * moyenne pour les nombres d'operations.</p>
 */
public final class DonneesCampagne {

    /** Dimensions d'une configuration. */
    public static final List<String> DIMENSIONS = Collections.unmodifiableList(
            Arrays.asList("taille", "forme", "repartition", "desordre"));

    private static final String[] COLONNES_REQUISES = {"experience", "taille", "forme", "repartition", "desordre",
        "graine", "algorithme", "comparaisons", "lectures", "ecritures", "acces", "tempsNs"};

    private final File fichier;
    private final Map<String, Integer> colonnes = new HashMap<>();
    private final List<String[]> lignes = new ArrayList<>();

    private DonneesCampagne(File fichier) {
        this.fichier = fichier;
    }

    /**
     * Lit un fichier de campagne.
     *
     * @param fichier le fichier CSV.
     * @return les donnees.
     * @throws IOException si le fichier est illisible ou n'est pas un fichier de campagne.
     */
    public static DonneesCampagne charger(File fichier) throws IOException {
        DonneesCampagne d = new DonneesCampagne(fichier);
        try (BufferedReader lecteur = new BufferedReader(new InputStreamReader(new FileInputStream(fichier),
                StandardCharsets.UTF_8))) {
            String entete = lecteur.readLine();
            if (entete == null) {
                throw new IOException("Le fichier est vide.");
            }
            String[] noms = entete.trim().split(",");
            for (int i = 0; i < noms.length; i++) {
                d.colonnes.put(noms[i].trim(), i);
            }
            for (String c : COLONNES_REQUISES) {
                if (!d.colonnes.containsKey(c)) {
                    throw new IOException("Ce fichier n'est pas un fichier de mesures du projet (colonne \u00ab " + c
                            + " \u00bb absente).");
                }
            }
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                String[] valeurs = ligne.split(",", -1);
                if (valeurs.length >= noms.length) {
                    d.lignes.add(valeurs);
                }
            }
        }
        if (d.lignes.isEmpty()) {
            throw new IOException("Le fichier ne contient aucune mesure.");
        }
        return d;
    }

    /** @return le fichier lu. */
    public File getFichier() {
        return fichier;
    }

    /** @return le nombre de mesures (lignes). */
    public int nombreMesures() {
        return lignes.size();
    }

    private String valeur(String[] ligne, String colonne) {
        return ligne[colonnes.get(colonne)];
    }

    /** @return les experiences presentes, dans l'ordre du fichier. */
    public List<String> experiences() {
        Set<String> e = new LinkedHashSet<>();
        for (String[] l : lignes) {
            e.add(valeur(l, "experience"));
        }
        return new ArrayList<>(e);
    }

    /**
     * Dimension portee en abscisse pour une experience.
     *
     * @param experience l'experience.
     * @return {@code taille} pour l'experience sur la taille, {@code desordre} sinon.
     */
    public String axeX(String experience) {
        if ("taille".equals(experience)) {
            return "taille";
        }
        return valeurs(experience, "desordre").size() > 1 || valeurs(experience, "taille").size() <= 1
                ? "desordre" : "taille";
    }

    /**
     * Valeurs distinctes d'une dimension pour une experience (triees numeriquement si possible).
     *
     * @param experience l'experience.
     * @param dimension  la dimension (voir {@link #DIMENSIONS}).
     * @return les valeurs.
     */
    public List<String> valeurs(String experience, String dimension) {
        Set<String> v = new LinkedHashSet<>();
        for (String[] l : lignes) {
            if (valeur(l, "experience").equals(experience)) {
                v.add(valeur(l, dimension));
            }
        }
        List<String> liste = new ArrayList<>(v);
        boolean numerique = true;
        for (String s : liste) {
            numerique &= s.matches("-?\\d+(\\.\\d+)?");
        }
        if (numerique) {
            liste.sort((a, b) -> Double.compare(Double.parseDouble(a), Double.parseDouble(b)));
        }
        return liste;
    }

    /**
     * @param experience l'experience.
     * @return les algorithmes mesures, dans l'ordre du fichier.
     */
    public List<String> algorithmes(String experience) {
        Set<String> a = new LinkedHashSet<>();
        for (String[] l : lignes) {
            if (valeur(l, "experience").equals(experience)) {
                a.add(valeur(l, "algorithme"));
            }
        }
        return new ArrayList<>(a);
    }

    /**
     * Calcule les courbes de tous les algorithmes.
     *
     * @param experience l'experience.
     * @param filtres    valeur imposee pour chaque dimension autre que l'abscisse.
     * @param mesure     la mesure.
     * @return pour chaque algorithme, la valeur agregee en fonction de l'abscisse.
     */
    public Map<String, SortedMap<Double, Double>> series(String experience, Map<String, String> filtres, Mesure mesure) {
        String x = axeX(experience);
        Map<String, Map<Double, List<Double>>> brut = new LinkedHashMap<>();
        for (String[] l : lignes) {
            if (!valeur(l, "experience").equals(experience)) {
                continue;
            }
            boolean garde = true;
            for (Map.Entry<String, String> f : filtres.entrySet()) {
                if (!f.getKey().equals(x) && f.getValue() != null && !valeur(l, f.getKey()).equals(f.getValue())) {
                    garde = false;
                    break;
                }
            }
            if (!garde) {
                continue;
            }
            double abscisse = Double.parseDouble(valeur(l, x));
            double v = Double.parseDouble(valeur(l, mesure.getColonneCSV())) * mesure.getFacteurCSV();
            Map<Double, List<Double>> serie = brut.get(valeur(l, "algorithme"));
            if (serie == null) {
                serie = new TreeMap<>();
                brut.put(valeur(l, "algorithme"), serie);
            }
            List<Double> points = serie.get(abscisse);
            if (points == null) {
                points = new ArrayList<>();
                serie.put(abscisse, points);
            }
            points.add(v);
        }
        Map<String, SortedMap<Double, Double>> resultat = new LinkedHashMap<>();
        for (Map.Entry<String, Map<Double, List<Double>>> e : brut.entrySet()) {
            SortedMap<Double, Double> serie = new TreeMap<>();
            for (Map.Entry<Double, List<Double>> p : e.getValue().entrySet()) {
                serie.put(p.getKey(), agreger(p.getValue(), mesure));
            }
            resultat.put(e.getKey(), serie);
        }
        return resultat;
    }

    /**
     * @param experience l'experience.
     * @return le nombre de tableaux (graines) par configuration.
     */
    public int nombreGraines(String experience) {
        return valeurs(experience, "graine").size();
    }

    private static double agreger(List<Double> valeurs, Mesure mesure) {
        if (mesure == Mesure.TEMPS) {
            List<Double> tri = new ArrayList<>(valeurs);
            Collections.sort(tri);
            int n = tri.size();
            return n % 2 == 1 ? tri.get(n / 2) : (tri.get(n / 2 - 1) + tri.get(n / 2)) / 2;
        }
        double somme = 0;
        for (double v : valeurs) {
            somme += v;
        }
        return somme / valeurs.size();
    }
}
