package ComparaisonTri.modele.application;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

/**
 * Etat de l'ecran "Resultats" : fichier de mesures ouvert, experience, mesure et filtres choisis,
 * algorithmes affiches, et production des figures par Python.
 * <p>
 * Chaque algorithme affiche occupe un emplacement (de 0 a {@value #SERIES_MAX} - 1) qui fixe sa
 * couleur : retirer une courbe ne change pas la couleur des autres.
 * </p>
 * <p>Proprietes notifiees : {@code fichiers}, {@code donnees}, {@code vue}, {@code python},
 * {@code figures}, ainsi que {@code etat} et {@code progression} (analyse Python).</p>
 */
public final class ModeleResultats extends ModeleTache {

    /** Nombre maximal de courbes affichees simultanement (une couleur distincte chacune). */
    public static final int SERIES_MAX = 8;

    /** Algorithmes affiches a l'ouverture d'un fichier (un representant de chaque grande famille). */
    public static final List<String> SELECTION_DEFAUT = Collections.unmodifiableList(Arrays.asList(
            "TriParInsertion", "TriFusion", "Quicksort", "TriParTas", "TimSort", "SmoothSort"));

    private List<File> fichiers = new ArrayList<>();
    private DonneesCampagne donnees;
    private String experience;
    private Mesure mesure = Mesure.COMPARAISONS;
    private final Map<String, String> filtres = new LinkedHashMap<>();
    private final String[] emplacements = new String[SERIES_MAX];
    private boolean echelleLog = true;
    private String[] python;
    private boolean pythonRecherche;
    private File dossierFigures;

    /** @return les fichiers de mesures disponibles. */
    public List<File> getFichiers() {
        return Collections.unmodifiableList(fichiers);
    }

    /** @param liste les fichiers de mesures disponibles. */
    public void setFichiers(List<File> liste) {
        this.fichiers = new ArrayList<>(liste);
        notifier("fichiers", getFichiers());
    }

    /** @return les donnees ouvertes, ou null. */
    public DonneesCampagne getDonnees() {
        return donnees;
    }

    /**
     * Ouvre un jeu de donnees : choisit la premiere experience et la selection par defaut.
     *
     * @param nouvelles les donnees.
     */
    public void setDonnees(DonneesCampagne nouvelles) {
        this.donnees = nouvelles;
        Arrays.fill(emplacements, null);
        choisirExperience(nouvelles.experiences().get(0));
        List<String> presents = nouvelles.algorithmes(experience);
        int k = 0;
        for (String a : SELECTION_DEFAUT) {
            if (presents.contains(a) && k < SERIES_MAX) {
                emplacements[k++] = a;
            }
        }
        for (int i = 0; k < Math.min(4, SERIES_MAX) && i < presents.size(); i++) {
            if (getEmplacement(presents.get(i)) < 0) {
                emplacements[k++] = presents.get(i);
            }
        }
        notifier("donnees", nouvelles);
    }

    /** @return l'experience affichee. */
    public String getExperience() {
        return experience;
    }

    /** @param nouvelle l'experience a afficher. */
    public void setExperience(String nouvelle) {
        choisirExperience(nouvelle);
        notifier("vue", null);
    }

    private void choisirExperience(String nouvelle) {
        this.experience = nouvelle;
        filtres.clear();
        String x = donnees.axeX(nouvelle);
        for (String dimension : DonneesCampagne.DIMENSIONS) {
            if (dimension.equals(x)) {
                continue;
            }
            List<String> valeurs = donnees.valeurs(nouvelle, dimension);
            String choix = valeurs.get(0);
            for (String prefere : new String[]{"mel", "uniforme", "100"}) {
                if (valeurs.contains(prefere)) {
                    choix = prefere;
                }
            }
            filtres.put(dimension, choix);
        }
    }

    /** @return la dimension en abscisse ({@code desordre} ou {@code taille}). */
    public String getAxeX() {
        return donnees == null ? "desordre" : donnees.axeX(experience);
    }

    /** @return les filtres (dimension vers valeur imposee), en lecture seule. */
    public Map<String, String> getFiltres() {
        return Collections.unmodifiableMap(filtres);
    }

    /**
     * @param dimension la dimension.
     * @param valeur    la valeur imposee.
     */
    public void setFiltre(String dimension, String valeur) {
        filtres.put(dimension, valeur);
        notifier("vue", null);
    }

    /** @return la mesure affichee. */
    public Mesure getMesure() {
        return mesure;
    }

    /** @param nouvelle la mesure a afficher. */
    public void setMesure(Mesure nouvelle) {
        this.mesure = nouvelle;
        notifier("vue", null);
    }

    /** @return vrai si l'axe vertical est logarithmique. */
    public boolean estEchelleLog() {
        return echelleLog;
    }

    /** @param log vrai pour une echelle logarithmique. */
    public void setEchelleLog(boolean log) {
        this.echelleLog = log;
        notifier("vue", null);
    }

    /**
     * @param algorithme un algorithme (ou null pour chercher un emplacement libre).
     * @return son emplacement (sa couleur), ou -1 s'il n'est pas affiche.
     */
    public int getEmplacement(String algorithme) {
        for (int i = 0; i < SERIES_MAX; i++) {
            if (java.util.Objects.equals(algorithme, emplacements[i])) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Affiche ou masque la courbe d'un algorithme.
     *
     * @param algorithme l'algorithme.
     * @return faux si la courbe ne peut pas etre ajoutee (deja {@value #SERIES_MAX} courbes).
     */
    public boolean basculer(String algorithme) {
        int i = getEmplacement(algorithme);
        if (i >= 0) {
            emplacements[i] = null;
        } else {
            int libre = getEmplacement(null);
            if (libre < 0) {
                return false;
            }
            emplacements[libre] = algorithme;
        }
        notifier("vue", null);
        return true;
    }

    /** @return les algorithmes affiches, par emplacement (null pour un emplacement libre). */
    public String[] getEmplacements() {
        return emplacements.clone();
    }

    /**
     * Courbes des algorithmes affiches, avec les filtres courants.
     *
     * @return pour chaque algorithme affiche, la mesure en fonction de l'abscisse.
     */
    public Map<String, SortedMap<Double, Double>> series() {
        Map<String, SortedMap<Double, Double>> resultat = new LinkedHashMap<>();
        if (donnees == null) {
            return resultat;
        }
        Map<String, SortedMap<Double, Double>> toutes = donnees.series(experience, filtres, mesure);
        for (String a : emplacements) {
            if (a != null && toutes.containsKey(a)) {
                resultat.put(a, toutes.get(a));
            }
        }
        return resultat;
    }

    /** @return la commande Python utilisable, ou null. */
    public String[] getPython() {
        return python;
    }

    /** @return vrai une fois la recherche de Python terminee. */
    public boolean estPythonRecherche() {
        return pythonRecherche;
    }

    /** @param commande la commande Python trouvee (null si aucune). */
    public void setPython(String[] commande) {
        this.python = commande;
        this.pythonRecherche = true;
        notifier("python", commande);
    }

    /** @return le dossier des figures affichees dans la galerie. */
    public File getDossierFigures() {
        return dossierFigures;
    }

    /** @param dossier le dossier des figures a afficher. */
    public void setDossierFigures(File dossier) {
        this.dossierFigures = dossier;
        notifier("figures", dossier);
    }
}
