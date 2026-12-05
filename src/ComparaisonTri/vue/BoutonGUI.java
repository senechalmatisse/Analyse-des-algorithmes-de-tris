package ComparaisonTri.vue;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import ComparaisonTri.modele.instrumentation.Observateur;

/**
 * Panneau des commandes de la visualisation.
 * <ul>
 *   <li>Debut / Fin (resultat) : revient a l'etat initial ou affiche le tableau trie ;</li>
 *   <li>Lecture / Pause : rejoue le tri a la vitesse choisie ;</li>
 *   <li>Pas precedent / Pas suivant : annule ou rejoue une seule operation ;</li>
 *   <li>Vitesse : de 1 a 100 000 operations par seconde (echelle logarithmique), avec trois
 *       vitesses predefinies ;</li>
 *   <li>Son : sonorise les acces (si une sortie audio est disponible).</li>
 * </ul>
 * <p>
 * L'animation utilise un {@link Timer} Swing : tout se passe dans le fil d'evenements de Swing
 * (l'ancienne version modifiait l'affichage depuis un autre fil et bouclait en continu pendant
 * les pauses, ce qui occupait inutilement le processeur).
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class BoutonGUI extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Periode de rafraichissement de l'animation (environ 30 images par seconde). */
    private static final int PERIODE_MS = 33;

    private final AffichageTableau affichage;
    private final LecteurTrace lecteur;
    private final Timer minuterie;
    private final JButton boutonLecture;
    private final JSlider curseurVitesse;
    private final JLabel etiquetteVitesse;
    private final JCheckBox caseSon;
    private SonTri son;
    private double reliquat;

    /**
     * @param affichage le panneau d'affichage du tableau.
     */
    public BoutonGUI(AffichageTableau affichage) {
        super(new FlowLayout(FlowLayout.CENTER, 6, 6));
        this.affichage = affichage;
        this.lecteur = affichage.getLecteur();

        JButton boutonDebut = new JButton("|< D\u00e9but");
        JButton boutonPrecedent = new JButton("< Pas pr\u00e9c\u00e9dent");
        boutonLecture = new JButton("Lecture");
        JButton boutonSuivant = new JButton("Pas suivant >");
        JButton boutonFin = new JButton("Fin (r\u00e9sultat) >|");

        curseurVitesse = new JSlider(0, 100, 50);
        etiquetteVitesse = new JLabel();
        etiquetteVitesse.setPreferredSize(new java.awt.Dimension(130, 20));
        JButton boutonLent = new JButton("Lente");
        JButton boutonRapide = new JButton("Rapide");
        JButton boutonTresRapide = new JButton("Tr\u00e8s rapide");
        caseSon = new JCheckBox("Son");

        minuterie = new Timer(PERIODE_MS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                animer();
            }
        });

        boutonDebut.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                arreter();
                lecteur.allerAuDebut();
                affichage.effacerMarques();
            }
        });
        boutonPrecedent.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                arreter();
                int position = lecteur.getPosition();
                if (lecteur.reculer()) {
                    affichage.marquerOperations(position - 1, position);
                }
            }
        });
        boutonLecture.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (minuterie.isRunning()) {
                    arreter();
                } else {
                    if (lecteur.estTermine()) {
                        lecteur.allerAuDebut();
                    }
                    reliquat = 0;
                    minuterie.start();
                    boutonLecture.setText("Pause");
                }
            }
        });
        boutonSuivant.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                arreter();
                int position = lecteur.getPosition();
                if (lecteur.avancer()) {
                    affichage.marquerOperations(position, position + 1);
                    jouerSon(position, position + 1);
                }
            }
        });
        boutonFin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                arreter();
                lecteur.allerALaFin();
                affichage.effacerMarques();
            }
        });

        curseurVitesse.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                mettreAJourEtiquetteVitesse();
            }
        });
        boutonLent.addActionListener(vitesse(10));
        boutonRapide.addActionListener(vitesse(50));
        boutonTresRapide.addActionListener(vitesse(80));

        caseSon.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (caseSon.isSelected() && son == null) {
                    son = SonTri.creer();
                    if (son == null) {
                        caseSon.setSelected(false);
                        caseSon.setEnabled(false);
                        caseSon.setToolTipText("Aucune sortie audio disponible sur cette machine");
                    }
                }
            }
        });

        add(boutonDebut);
        add(boutonPrecedent);
        add(boutonLecture);
        add(boutonSuivant);
        add(boutonFin);
        add(new JLabel("   Vitesse :"));
        add(curseurVitesse);
        add(etiquetteVitesse);
        add(boutonLent);
        add(boutonRapide);
        add(boutonTresRapide);
        add(caseSon);
        mettreAJourEtiquetteVitesse();
    }

    private ActionListener vitesse(final int valeurCurseur) {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                curseurVitesse.setValue(valeurCurseur);
            }
        };
    }

    /** @return le nombre d'operations rejouees par seconde (1 a 100 000, echelle logarithmique). */
    private double operationsParSeconde() {
        return Math.pow(10, curseurVitesse.getValue() / 20.0);
    }

    private void mettreAJourEtiquetteVitesse() {
        double v = operationsParSeconde();
        etiquetteVitesse.setText(String.format(Locale.FRANCE, "%,.0f op./s", v));
    }

    private void arreter() {
        minuterie.stop();
        boutonLecture.setText("Lecture");
    }

    /** Une image de l'animation : rejoue les operations prevues pendant la periode. */
    private void animer() {
        reliquat += operationsParSeconde() * PERIODE_MS / 1000.0;
        int nombre = (int) reliquat;
        if (nombre == 0) {
            return;
        }
        reliquat -= nombre;

        int debut = lecteur.getPosition();
        for (int k = 0; k < nombre && lecteur.avancer(); k++) {
            // rejoue les operations
        }
        int fin = lecteur.getPosition();
        affichage.marquerOperations(debut, fin);
        jouerSon(debut, fin);

        if (lecteur.estTermine()) {
            arreter();
            affichage.effacerMarques();
        }
    }

    /** Joue les valeurs des derniers elements compares ou ecrits entre deux positions de la trace. */
    private void jouerSon(int debut, int fin) {
        if (son == null || !caseSon.isSelected() || fin <= debut) {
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
        son.jouer(java.util.Arrays.copyOf(valeurs, nombre), lecteur.getValeurMax(), PERIODE_MS + 10);
    }
}
