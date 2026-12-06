package ComparaisonTri.modele.application;

import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.FicheAlgorithme;
import ComparaisonTri.modele.donnees.ResultatMesure;
import ComparaisonTri.modele.generateur.MesuresDesordre;

/**
 * Resultats d'une comparaison : pour chaque algorithme, une mesure par tableau trie.
 */
public final class ResultatsComparaison {

    private final ParametresTableau parametres;
    private final List<MesuresDesordre> desordres;
    private final int nombreTableaux;
    private final Map<String, List<ResultatMesure>> mesures;
    private final List<String> ignores;
    private final double dureeSecondes;

    /**
     * @param parametres     les parametres des tableaux.
     * @param desordres      les mesures de desordre de chaque tableau.
     * @param nombreTableaux le nombre de tableaux differents.
     * @param mesures        les mesures, par identifiant d'algorithme (ordre du catalogue).
     * @param ignores        les algorithmes non mesures (trop lents pour cette taille).
     * @param dureeSecondes  la duree totale de la comparaison.
     */
    public ResultatsComparaison(ParametresTableau parametres, List<MesuresDesordre> desordres, int nombreTableaux,
                                Map<String, List<ResultatMesure>> mesures, List<String> ignores, double dureeSecondes) {
        this.parametres = parametres;
        this.desordres = Collections.unmodifiableList(new ArrayList<>(desordres));
        this.nombreTableaux = nombreTableaux;
        this.mesures = Collections.unmodifiableMap(new LinkedHashMap<>(mesures));
        this.ignores = Collections.unmodifiableList(new ArrayList<>(ignores));
        this.dureeSecondes = dureeSecondes;
    }

    /** @return les parametres des tableaux. */
    public ParametresTableau getParametres() {
        return parametres;
    }

    /** @return les mesures de desordre du premier tableau. */
    public MesuresDesordre getDesordre() {
        return desordres.get(0);
    }

    /** @return le nombre de tableaux differents tries par chaque algorithme. */
    public int getNombreTableaux() {
        return nombreTableaux;
    }

    /** @return la duree totale de la comparaison, en secondes. */
    public double getDureeSecondes() {
        return dureeSecondes;
    }

    /** @return les identifiants des algorithmes mesures. */
    public List<String> algorithmes() {
        return new ArrayList<>(mesures.keySet());
    }

    /** @return les identifiants des algorithmes ignores (trop lents pour cette taille). */
    public List<String> getIgnores() {
        return ignores;
    }

    /**
     * @param algorithme identifiant de l'algorithme.
     * @param mesure     la mesure.
     * @return les valeurs de la mesure, une par tableau trie.
     */
    public double[] valeurs(String algorithme, Mesure mesure) {
        List<ResultatMesure> liste = mesures.get(algorithme);
        double[] v = new double[liste.size()];
        for (int i = 0; i < v.length; i++) {
            v[i] = mesure.de(liste.get(i));
        }
        return v;
    }

    /**
     * Valeur representative : mediane pour le temps (robuste au bruit), moyenne sinon.
     *
     * @param algorithme identifiant de l'algorithme.
     * @param mesure     la mesure.
     * @return la valeur.
     */
    public double valeur(String algorithme, Mesure mesure) {
        double[] v = valeurs(algorithme, mesure);
        if (v.length == 0) {
            return Double.NaN;
        }
        if (mesure == Mesure.TEMPS) {
            double[] tri = v.clone();
            Arrays.sort(tri);
            return tri.length % 2 == 1 ? tri[tri.length / 2] : (tri[tri.length / 2 - 1] + tri[tri.length / 2]) / 2;
        }
        double somme = 0;
        for (double x : v) {
            somme += x;
        }
        return somme / v.length;
    }

    /**
     * @param mesure la mesure.
     * @return les identifiants des algorithmes classes par valeur croissante.
     */
    public List<String> classement(final Mesure mesure) {
        List<String> liste = algorithmes();
        liste.sort((a, b) -> Double.compare(valeur(a, mesure), valeur(b, mesure)));
        return liste;
    }

    /**
     * Exporte toutes les mesures au format CSV des campagnes (experience {@code comparaison}) :
     * le fichier peut etre rouvert dans l'ecran des resultats ou analyse avec Python.
     *
     * @param fichier le fichier a ecrire.
     * @throws IOException en cas d'erreur d'ecriture.
     */
    public void exporterCSV(File fichier) throws IOException {
        try (PrintWriter sortie = new PrintWriter(new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {
            sortie.println(ServiceCampagne.ENTETE_CSV);
            for (Map.Entry<String, List<ResultatMesure>> e : mesures.entrySet()) {
                FicheAlgorithme fiche = CatalogueTris.creer(e.getKey()).getFiche();
                int k = 0;
                for (ResultatMesure r : e.getValue()) {
                    MesuresDesordre m = desordres.get(k);
                    sortie.println(String.format(Locale.ROOT, "comparaison,%d,%s,%s,%d,%d,%d,%.6f,%d,%d,%d,%d,%d,%.3f,%s,%s,%d,%d,%s",
                            parametres.getTaille(), parametres.getForme().getCode(), parametres.getRepartition().getCode(),
                            parametres.getQuantite(), parametres.getGraine() + k, m.getInversions(), m.getTauxInversions(),
                            m.getDescentes(), m.getRem(), m.getExc(), m.getHam(), m.getDeplacementMax(),
                            m.getDeplacementMoyen(), e.getKey(), fiche.getFamille().name(), fiche.estStable() ? 1 : 0,
                            fiche.estAdaptatif() ? 1 : 0, r.versCSV()));
                    k++;
                }
            }
        }
    }
}
