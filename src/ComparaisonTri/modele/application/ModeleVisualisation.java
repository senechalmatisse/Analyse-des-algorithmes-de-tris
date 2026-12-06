package ComparaisonTri.modele.application;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ComparaisonTri.modele.instrumentation.LecteurTrace;

/**
 * Etat de l'ecran "Voir un tri" : un ou deux tris enregistres (mode duel), lecture en cours,
 * vitesse et son.
 * <p>Les deux tris d'un duel avancent au meme rythme d'operations par seconde : celui qui fait
 * le moins d'operations termine le premier.</p>
 * <p>Proprietes notifiees : {@code etat}, {@code traces}, {@code position}, {@code lecture},
 * {@code vitesse}, {@code son}.</p>
 */
public final class ModeleVisualisation extends ModeleTache {

    /** Vitesse minimale, en operations par seconde. */
    public static final double VITESSE_MIN = 1;

    /** Vitesse maximale, en operations par seconde. */
    public static final double VITESSE_MAX = 100_000;

    private List<LecteurTrace> lecteurs = new ArrayList<>();
    private List<String> titres = new ArrayList<>();
    private ParametresTableau parametres;
    private boolean enLecture;
    private double vitesse = 200;
    private boolean son;
    private int[] debuts = new int[0];
    private int[] fins = new int[0];

    /** @return les lecteurs des tris enregistres (un, ou deux pour un duel). */
    public List<LecteurTrace> getLecteurs() {
        return Collections.unmodifiableList(lecteurs);
    }

    /** @return les titres des tris (nom des algorithmes). */
    public List<String> getTitres() {
        return Collections.unmodifiableList(titres);
    }

    /** @return les parametres des tableaux tries, ou null. */
    public ParametresTableau getParametres() {
        return parametres;
    }

    /**
     * Remplace les tris affiches.
     *
     * @param nouveaux       les lecteurs.
     * @param nouveauxTitres leurs titres.
     * @param params         les parametres du tableau.
     */
    public void setTraces(List<LecteurTrace> nouveaux, List<String> nouveauxTitres, ParametresTableau params) {
        this.lecteurs = new ArrayList<>(nouveaux);
        this.titres = new ArrayList<>(nouveauxTitres);
        this.parametres = params;
        this.enLecture = false;
        this.debuts = new int[nouveaux.size()];
        this.fins = new int[nouveaux.size()];
        notifier("traces", getLecteurs());
    }

    /** @return vrai si la lecture automatique est en cours. */
    public boolean estEnLecture() {
        return enLecture;
    }

    /** @param lecture vrai pour lancer la lecture automatique. */
    public void setEnLecture(boolean lecture) {
        this.enLecture = lecture;
        notifier("lecture", lecture);
    }

    /** @return la vitesse en operations par seconde. */
    public double getVitesse() {
        return vitesse;
    }

    /** @param operationsParSeconde la vitesse, bornee a [{@value #VITESSE_MIN}, {@value #VITESSE_MAX}]. */
    public void setVitesse(double operationsParSeconde) {
        this.vitesse = Math.max(VITESSE_MIN, Math.min(VITESSE_MAX, operationsParSeconde));
        notifier("vitesse", vitesse);
    }

    /** @return vrai si le son est active. */
    public boolean estSon() {
        return son;
    }

    /** @param actif vrai pour activer le son. */
    public void setSon(boolean actif) {
        this.son = actif;
        notifier("son", actif);
    }

    /** @return le nombre maximal d'operations parmi les tris affiches. */
    public int nombreEtapesMax() {
        int m = 0;
        for (LecteurTrace l : lecteurs) {
            m = Math.max(m, l.nombreEtapes());
        }
        return m;
    }

    /** @return la position commune (la plus avancee) dans les traces. */
    public int getPosition() {
        int p = 0;
        for (LecteurTrace l : lecteurs) {
            p = Math.max(p, l.getPosition());
        }
        return p;
    }

    /** @return vrai si tous les tris sont termines. */
    public boolean estTermine() {
        for (LecteurTrace l : lecteurs) {
            if (!l.estTermine()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Signale que les lecteurs ont avance (ou recule) : pour chaque tri, les operations rejouees
     * vont de {@code debuts[k]} (inclus) a {@code fins[k]} (exclu).
     *
     * @param nouveauxDebuts positions avant le deplacement.
     * @param nouvellesFins  positions apres le deplacement.
     */
    public void signalerDeplacement(int[] nouveauxDebuts, int[] nouvellesFins) {
        this.debuts = nouveauxDebuts.clone();
        this.fins = nouvellesFins.clone();
        notifier("position", getPosition());
    }

    /**
     * @param k numero du tri.
     * @return premiere operation rejouee lors du dernier deplacement.
     */
    public int getDebut(int k) {
        return debuts[k];
    }

    /**
     * @param k numero du tri.
     * @return position apres le dernier deplacement.
     */
    public int getFin(int k) {
        return fins[k];
    }
}
