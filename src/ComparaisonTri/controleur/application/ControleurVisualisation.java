package ComparaisonTri.controleur.application;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.Timer;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.ModeleVisualisation;
import ComparaisonTri.modele.application.ParametresTableau;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.instrumentation.LecteurTrace;
import ComparaisonTri.modele.instrumentation.Observateur;
import ComparaisonTri.routeur.Destination;
import ComparaisonTri.vue.SonTri;
import ComparaisonTri.vue.application.EcranVisualisation;

/**
 * Controleur de l'ecran "Voir un tri" : enregistre le(s) tri(s), puis anime la lecture au
 * rythme choisi (minuterie Swing, donc dans le fil de l'interface).
 */
public final class ControleurVisualisation implements EcranVisualisation.Actions, Destination {

    private static final int PERIODE_MS = 33;

    private final ModeleVisualisation modele;
    private final EcranVisualisation vue;
    private final Timer minuterie;
    private double reliquat;
    private SonTri son;

    /**
     * @param modele le modele de l'ecran.
     * @param vue    la vue.
     */
    public ControleurVisualisation(ModeleVisualisation modele, EcranVisualisation vue) {
        this.modele = modele;
        this.vue = vue;
        this.minuterie = new Timer(PERIODE_MS, e -> animer());
        vue.setActions(this);
        ControleurParametres.lier(vue.getPanneauParametres());
    }

    @Override
    public JComponent getVue() {
        return vue;
    }

    @Override
    public void activer(Object contexte) {
        if (contexte instanceof DemandeVisualisation) {
            DemandeVisualisation d = (DemandeVisualisation) contexte;
            vue.choisirAlgorithme(d.getAlgorithme());
            if (d.getParametres() != null) {
                vue.getPanneauParametres().ecrire(d.getParametres());
            }
            preparer();
        }
    }

    @Override
    public void preparer() {
        final ParametresTableau p;
        try {
            p = vue.getPanneauParametres().lire();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(vue, e.getMessage(), "Donn\u00e9es invalides", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final List<String> algorithmes = vue.getAlgorithmes();
        pause();
        new TacheDeFond<List<LecteurTrace>>(modele, "Enregistrement du tri\u2026") {
            @Override
            protected List<LecteurTrace> calculer() {
                List<LecteurTrace> lecteurs = new ArrayList<>();
                for (String a : algorithmes) {
                    verifierAnnulation();
                    // meme graine : les deux algorithmes d'un duel trient exactement le meme tableau
                    Generateur g = p.generateur(0);
                    lecteurs.add(LecteurTrace.enregistrer(g, CatalogueTris.creer(a)));
                }
                return lecteurs;
            }

            @Override
            protected void reussite(List<LecteurTrace> lecteurs) {
                reliquat = 0;
                modele.setTraces(lecteurs, algorithmes, p);
                // vitesse de depart : l'animation complete dure une vingtaine de secondes
                modele.setVitesse(Math.max(20, Math.min(20_000, modele.nombreEtapesMax() / 20.0)));
                boolean tronque = false;
                for (LecteurTrace l : lecteurs) {
                    tronque |= l.estTronquee();
                }
                modele.setEtat(EtatTache.TERMINE, tronque
                        ? "Tri trop long pour \u00eatre rejou\u00e9 en entier : la fin de l'animation saute directement au "
                        + "r\u00e9sultat. R\u00e9duisez le nombre d'\u00e9l\u00e9ments pour tout voir."
                        : "Pr\u00eat : cliquez sur Lecture (ou appuyez sur la barre d'espace).");
                vue.donnerFocusAnimation();
            }
        }.lancer();
    }

    @Override
    public void lecturePause() {
        if (modele.getLecteurs().isEmpty()) {
            return;
        }
        if (modele.estEnLecture()) {
            pause();
            return;
        }
        if (modele.estTermine()) {
            debut();
        }
        reliquat = 0;
        modele.setEnLecture(true);
        minuterie.start();
    }

    /** Met la lecture en pause (par exemple quand l'utilisateur quitte l'ecran). */
    public void pause() {
        minuterie.stop();
        if (modele.estEnLecture()) {
            modele.setEnLecture(false);
        }
    }

    private void animer() {
        reliquat += modele.getVitesse() * PERIODE_MS / 1000.0;
        int nombre = (int) reliquat;
        if (nombre == 0) {
            return;
        }
        reliquat -= nombre;
        deplacer(nombre);
        if (modele.estTermine()) {
            pause();
        }
    }

    private void deplacer(int nombre) {
        List<LecteurTrace> lecteurs = modele.getLecteurs();
        int[] debuts = new int[lecteurs.size()];
        int[] fins = new int[lecteurs.size()];
        for (int k = 0; k < lecteurs.size(); k++) {
            LecteurTrace l = lecteurs.get(k);
            debuts[k] = l.getPosition();
            for (int i = 0; i < nombre && l.avancer(); i++) {
                // rejoue les operations
            }
            fins[k] = l.getPosition();
        }
        modele.signalerDeplacement(debuts, fins);
        jouerSon(lecteurs.get(0), debuts[0], fins[0]);
    }

    @Override
    public void pasSuivant() {
        pause();
        deplacer(1);
    }

    @Override
    public void pasPrecedent() {
        pause();
        List<LecteurTrace> lecteurs = modele.getLecteurs();
        int[] debuts = new int[lecteurs.size()];
        int[] fins = new int[lecteurs.size()];
        for (int k = 0; k < lecteurs.size(); k++) {
            LecteurTrace l = lecteurs.get(k);
            l.reculer();
            debuts[k] = l.getPosition();
            fins[k] = l.estAuDebut() && l.getPosition() == 0 ? 0 : Math.min(l.nombreEtapes(), l.getPosition() + 1);
        }
        modele.signalerDeplacement(debuts, fins);
    }

    @Override
    public void debut() {
        pause();
        for (LecteurTrace l : modele.getLecteurs()) {
            l.allerAuDebut();
        }
        int[] zeros = new int[modele.getLecteurs().size()];
        modele.signalerDeplacement(zeros, zeros);
    }

    @Override
    public void fin() {
        pause();
        int[] positions = new int[modele.getLecteurs().size()];
        for (int k = 0; k < positions.length; k++) {
            LecteurTrace l = modele.getLecteurs().get(k);
            l.allerALaFin();
            positions[k] = l.getPosition();
        }
        modele.signalerDeplacement(positions, positions);
    }

    @Override
    public void allerA(int position) {
        if (modele.getLecteurs().isEmpty()) {
            return;
        }
        pause();
        int[] positions = new int[modele.getLecteurs().size()];
        for (int k = 0; k < positions.length; k++) {
            LecteurTrace l = modele.getLecteurs().get(k);
            l.allerA(Math.min(position, l.nombreEtapes()));
            positions[k] = l.getPosition();
        }
        modele.signalerDeplacement(positions, positions);
    }

    @Override
    public void choisirVitesse(double operationsParSeconde) {
        modele.setVitesse(operationsParSeconde);
    }

    @Override
    public void choisirSon(boolean actif) {
        if (actif && son == null) {
            son = SonTri.creer();
            if (son == null) {
                JOptionPane.showMessageDialog(vue, "Aucune sortie audio n'est disponible sur cet ordinateur.", "Son",
                        JOptionPane.INFORMATION_MESSAGE);
                modele.setSon(false);
                return;
            }
        }
        modele.setSon(actif);
    }

    /** Joue les valeurs des derniers elements lus ou ecrits (meme principe que la fenetre historique). */
    private void jouerSon(LecteurTrace lecteur, int debut, int fin) {
        if (son == null || !modele.estSon() || fin <= debut) {
            return;
        }
        int[] valeurs = new int[3];
        int nombre = 0;
        for (int k = fin - 1; k >= debut && nombre < valeurs.length; k--) {
            int type = lecteur.type(k);
            int indice = lecteur.a(k);
            if ((type == Observateur.ECRITURE || type == Observateur.ECHANGE || type == Observateur.LECTURE)
                    && indice >= 0 && indice < lecteur.taille()) {
                valeurs[nombre++] = lecteur.valeur(indice);
            }
        }
        son.jouer(Arrays.copyOf(valeurs, nombre), lecteur.getValeurMax(), PERIODE_MS + 10);
    }

    /** Libere la sortie audio (fermeture de l'application). */
    public void arreter() {
        pause();
        if (son != null) {
            son.fermer();
        }
    }
}
