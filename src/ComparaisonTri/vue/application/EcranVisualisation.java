package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.KeyStroke;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.application.ModeleVisualisation;
import ComparaisonTri.modele.instrumentation.LecteurTrace;
import ComparaisonTri.vue.AffichageTableau;

/**
 * Ecran "Voir un tri" : un tri anime pas a pas, ou deux tris en duel sur le meme tableau.
 */
public final class EcranVisualisation extends Ecran {

    private static final long serialVersionUID = 1L;

    /** Actions de l'utilisateur, traitees par le controleur. */
    public interface Actions {
        /** Enregistrer le(s) tri(s) choisi(s) sur les donnees choisies. */
        void preparer();

        /** Lancer ou mettre en pause la lecture. */
        void lecturePause();

        /** Rejouer une operation. */
        void pasSuivant();

        /** Annuler la derniere operation rejouee. */
        void pasPrecedent();

        /** Revenir au tableau de depart. */
        void debut();

        /** Aller au tableau trie. */
        void fin();

        /** @param position aller a cette operation. */
        void allerA(int position);

        /** @param operationsParSeconde la vitesse de lecture. */
        void choisirVitesse(double operationsParSeconde);

        /** @param actif vrai pour entendre le tri. */
        void choisirSon(boolean actif);
    }

    private final ModeleVisualisation modele;
    private final JComboBox<String> algorithme = new JComboBox<>(CatalogueTris.noms().toArray(new String[0]));
    private final JCheckBox duel = new JCheckBox("Duel : comparer avec un second algorithme");
    private final JComboBox<String> second = new JComboBox<>(CatalogueTris.noms().toArray(new String[0]));
    private final PanneauParametres parametres = new PanneauParametres(120, 2000, true);
    private final Bouton preparer = new Bouton("Pr\u00e9parer le tri", Icones.icone(Icones.Nom.VOIR, 18, Color.WHITE),
            Bouton.Style.PRINCIPAL);
    private final BarreProgression progression = new BarreProgression(270);

    private final CardLayout cartes = new CardLayout();
    private final JPanel zone = Theme.transparent(cartes);
    private final JPanel affichages = new JPanel(new GridLayout(1, 1, 0, 8));
    private final List<AffichageTableau> tableaux = new ArrayList<>();
    private final Bouton boutonDebut = commande(Icones.Nom.DEBUT, "Revenir au tableau de d\u00e9part (D\u00e9but)");
    private final Bouton boutonPrecedent = commande(Icones.Nom.PAS_PRECEDENT, "Op\u00e9ration pr\u00e9c\u00e9dente (fl\u00e8che gauche)");
    private final Bouton boutonLecture = new Bouton("Lecture", Icones.icone(Icones.Nom.LECTURE, 16, Color.WHITE),
            Bouton.Style.PRINCIPAL);
    private final Bouton boutonSuivant = commande(Icones.Nom.PAS_SUIVANT, "Op\u00e9ration suivante (fl\u00e8che droite)");
    private final Bouton boutonFin = commande(Icones.Nom.FIN, "Aller directement au r\u00e9sultat (Fin)");
    private final JSlider vitesse = new JSlider(0, 100, 46);
    private final JLabel texteVitesse = Theme.legende(" ");
    private final JCheckBox son = new JCheckBox("Son");
    private final JSlider position = new JSlider(0, 1, 0);
    private final JLabel textePosition = Theme.legende(" ");
    private boolean miseAJour;
    private Actions actions;

    /** @param modele le modele observe. */
    public EcranVisualisation(ModeleVisualisation modele) {
        super("Voir un tri en action",
                "Chaque barre est une valeur du tableau. Regardez l'algorithme comparer et d\u00e9placer les valeurs jusqu'au tableau tri\u00e9.");
        this.modele = modele;
        algorithme.setRenderer(renduAlgorithme());
        second.setRenderer(renduAlgorithme());
        parametres.choisirScenario(ComparaisonTri.modele.application.ScenarioDonnees.ALEATOIRE);
        algorithme.setSelectedItem("TriParInsertion");
        second.setSelectedItem("TriFusion");
        second.setEnabled(false);
        duel.setOpaque(false);
        duel.addActionListener(e -> second.setEnabled(duel.isSelected() && preparer.isEnabled()));

        JPanel contenu = Theme.transparent(new BorderLayout(18, 0));
        contenu.add(colonneGauche(), BorderLayout.WEST);
        contenu.add(colonneDroite(), BorderLayout.CENTER);
        setContenu(contenu);

        modele.ajouterEcouteur(e -> {
            switch (e.getPropertyName()) {
                case "traces":
                    afficherTraces();
                    break;
                case "position":
                    afficherPosition();
                    break;
                case "lecture":
                    afficherLecture();
                    break;
                case "vitesse":
                    afficherVitesse();
                    break;
                case "etat":
                    actualiserEtat();
                    break;
                case "son":
                    son.setSelected(modele.estSon());
                    break;
                default:
                    break;
            }
        });
        progression.lier(modele);
        afficherVitesse();
        actualiserEtat();
    }

    private static DefaultListCellRenderer renduAlgorithme() {
        return new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index, boolean choisi,
                                                          boolean focus) {
                return super.getListCellRendererComponent(liste, valeur == null ? "" : Libelles.algorithme(
                        valeur.toString()), index, choisi, focus);
            }
        };
    }

    private Bouton commande(Icones.Nom icone, String aide) {
        Bouton b = new Bouton("", Icones.icone(icone, 18, Theme.ENCRE), Bouton.Style.SECONDAIRE);
        b.setBorder(Theme.marges(6, 10, 6, 10));
        b.setToolTipText(aide);
        b.getAccessibleContext().setAccessibleName(aide);
        return b;
    }

    private JComponent colonneGauche() {
        JPanel carte = Theme.carte(null);
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.add(Theme.sousTitre("1. L'algorithme"));
        carte.add(Box.createVerticalStrut(8));
        for (JComponent c : new JComponent[]{algorithme, duel, second}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
            carte.add(c);
            carte.add(Box.createVerticalStrut(6));
        }
        carte.add(Box.createVerticalStrut(12));
        carte.add(Theme.sousTitre("2. Les donn\u00e9es"));
        carte.add(Box.createVerticalStrut(8));
        parametres.setAlignmentX(LEFT_ALIGNMENT);
        carte.add(parametres);
        carte.add(Box.createVerticalStrut(16));
        preparer.setAlignmentX(LEFT_ALIGNMENT);
        preparer.addActionListener(e -> actions.preparer());
        carte.add(preparer);
        carte.add(Box.createVerticalStrut(10));
        progression.setAlignmentX(LEFT_ALIGNMENT);
        carte.add(progression);
        JPanel colonne = Theme.transparent(new BorderLayout());
        colonne.add(carte, BorderLayout.NORTH);
        javax.swing.JScrollPane s = defilement(colonne);
        s.setPreferredSize(new Dimension(350, 100));
        return s;
    }

    private JComponent colonneDroite() {
        JPanel vide = Theme.carte(new java.awt.GridBagLayout());
        JPanel message = Theme.transparent(null);
        message.setLayout(new BoxLayout(message, BoxLayout.Y_AXIS));
        JLabel icone = new JLabel(Icones.icone(Icones.Nom.VOIR, 44, Theme.AXE));
        icone.setAlignmentX(CENTER_ALIGNMENT);
        JLabel t1 = Theme.sousTitre("Choisissez un algorithme et des donn\u00e9es");
        t1.setAlignmentX(CENTER_ALIGNMENT);
        JLabel t2 = Theme.paragraphe("Puis cliquez sur \u00ab Pr\u00e9parer le tri \u00bb. Conseil : commencez avec une centaine "
                + "d'\u00e9l\u00e9ments, et essayez le mode duel pour voir deux algorithmes trier le m\u00eame tableau.", 380,
                Theme.ENCRE_SECONDAIRE);
        t2.setAlignmentX(CENTER_ALIGNMENT);
        message.add(icone);
        message.add(Box.createVerticalStrut(12));
        message.add(t1);
        message.add(Box.createVerticalStrut(6));
        message.add(t2);
        vide.add(message);

        JPanel lecture = Theme.carte(new BorderLayout(0, 10));
        affichages.setOpaque(false);
        lecture.add(affichages, BorderLayout.CENTER);
        lecture.add(commandes(), BorderLayout.SOUTH);
        raccourcis(lecture);

        zone.add(vide, "vide");
        zone.add(lecture, "lecture");
        cartes.show(zone, "vide");
        return zone;
    }

    private JComponent commandes() {
        JPanel bas = Theme.transparent(null);
        bas.setLayout(new BoxLayout(bas, BoxLayout.Y_AXIS));

        JPanel lignePosition = Theme.transparent(new BorderLayout(10, 0));
        position.setOpaque(false);
        position.setToolTipText("Faites glisser pour avancer ou reculer dans le tri");
        position.addChangeListener(e -> {
            if (!miseAJour && actions != null) {
                actions.allerA(position.getValue());
            }
        });
        textePosition.setPreferredSize(new Dimension(330, 18));
        lignePosition.add(position, BorderLayout.CENTER);
        lignePosition.add(textePosition, BorderLayout.EAST);
        bas.add(lignePosition);
        bas.add(Box.createVerticalStrut(6));

        JPanel ligne = Theme.transparent(new BorderLayout(16, 0));
        JPanel boutons = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 6, 0));
        boutonLecture.setToolTipText("Lancer ou mettre en pause l'animation (barre d'espace)");
        boutonLecture.setPreferredSize(new Dimension(118, 36));
        boutonDebut.addActionListener(e -> actions.debut());
        boutonPrecedent.addActionListener(e -> actions.pasPrecedent());
        boutonLecture.addActionListener(e -> actions.lecturePause());
        boutonSuivant.addActionListener(e -> actions.pasSuivant());
        boutonFin.addActionListener(e -> actions.fin());
        for (JComponent c : new JComponent[]{boutonDebut, boutonPrecedent, boutonLecture, boutonSuivant, boutonFin}) {
            boutons.add(c);
        }
        JPanel reglages = Theme.transparent(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        reglages.add(Theme.texte("Vitesse"));
        vitesse.setOpaque(false);
        vitesse.setPreferredSize(new Dimension(150, 30));
        vitesse.setToolTipText("Nombre d'op\u00e9rations rejou\u00e9es par seconde");
        vitesse.addChangeListener(e -> {
            if (!miseAJour && actions != null) {
                actions.choisirVitesse(Math.pow(10, vitesse.getValue() / 20.0));
            }
        });
        texteVitesse.setPreferredSize(new Dimension(98, 18));
        reglages.add(vitesse);
        reglages.add(texteVitesse);
        son.setOpaque(false);
        son.setToolTipText("Chaque valeur lue ou \u00e9crite produit une note : plus la valeur est grande, plus la note est aigu\u00eb");
        son.addActionListener(e -> actions.choisirSon(son.isSelected()));
        reglages.add(son);
        ligne.add(boutons, BorderLayout.WEST);
        ligne.add(reglages, BorderLayout.EAST);
        bas.add(ligne);
        bas.add(Box.createVerticalStrut(8));
        bas.add(legende());
        return bas;
    }

    private static JComponent legende() {
        JPanel l = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        Object[][] elements = {{AffichageTableau.COMPARAISON, "comparaison"}, {AffichageTableau.LECTURE, "lecture"},
            {AffichageTableau.ECRITURE, "\u00e9criture (d\u00e9placement)"}, {AffichageTableau.BARRE, "valeur"},
            {AffichageTableau.TRIE, "tableau tri\u00e9"}};
        for (Object[] e : elements) {
            JLabel carre = new JLabel();
            carre.setOpaque(true);
            carre.setBackground((Color) e[0]);
            carre.setPreferredSize(new Dimension(11, 11));
            l.add(carre);
            JLabel texte = Theme.legende(" " + e[1]);
            texte.setBorder(Theme.marges(0, 0, 0, 16));
            l.add(texte);
        }
        return l;
    }

    private void raccourcis(JComponent zoneLecture) {
        Object[][] touches = {{KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "lecture"},
            {KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "suivant"}, {KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "precedent"},
            {KeyStroke.getKeyStroke(KeyEvent.VK_HOME, 0), "debut"}, {KeyStroke.getKeyStroke(KeyEvent.VK_END, 0), "fin"}};
        for (Object[] t : touches) {
            affichages.getInputMap(JComponent.WHEN_FOCUSED).put((KeyStroke) t[0], t[1]);
        }
        affichages.getActionMap().put("lecture", action(() -> actions.lecturePause()));
        affichages.getActionMap().put("suivant", action(() -> actions.pasSuivant()));
        affichages.getActionMap().put("precedent", action(() -> actions.pasPrecedent()));
        affichages.getActionMap().put("debut", action(() -> actions.debut()));
        affichages.getActionMap().put("fin", action(() -> actions.fin()));
        affichages.setFocusable(true);
        affichages.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                affichages.requestFocusInWindow();
            }
        });
    }

    private static AbstractAction action(final Runnable r) {
        return new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
    }

    /** @param a les actions de l'utilisateur (le controleur). */
    public void setActions(Actions a) {
        this.actions = a;
    }

    /** @return le formulaire des donnees. */
    public PanneauParametres getPanneauParametres() {
        return parametres;
    }

    /** @return les algorithmes choisis (un, ou deux en mode duel). */
    public List<String> getAlgorithmes() {
        List<String> l = new ArrayList<>();
        l.add((String) algorithme.getSelectedItem());
        if (duel.isSelected()) {
            l.add((String) second.getSelectedItem());
        }
        return l;
    }

    /** @param identifiant l'algorithme a selectionner (le mode duel est desactive). */
    public void choisirAlgorithme(String identifiant) {
        algorithme.setSelectedItem(identifiant);
        duel.setSelected(false);
        second.setEnabled(false);
    }

    /** Donne le focus a la zone d'animation (pour les raccourcis clavier). */
    public void donnerFocusAnimation() {
        affichages.requestFocusInWindow();
    }

    private void actualiserEtat() {
        boolean enCours = modele.getEtat().estEnCours();
        preparer.setEnabled(!enCours);
        preparer.setText(enCours ? "Pr\u00e9paration\u2026" : "Pr\u00e9parer le tri");
        parametres.setActif(!enCours);
        algorithme.setEnabled(!enCours);
        duel.setEnabled(!enCours);
        second.setEnabled(!enCours && duel.isSelected());
    }

    private void afficherTraces() {
        affichages.removeAll();
        tableaux.clear();
        List<LecteurTrace> lecteurs = modele.getLecteurs();
        affichages.setLayout(new GridLayout(Math.max(1, lecteurs.size()), 1, 0, 10));
        for (int k = 0; k < lecteurs.size(); k++) {
            AffichageTableau a = new AffichageTableau(lecteurs.get(k));
            a.setTitre(lecteurs.size() > 1 ? Libelles.algorithme(modele.getTitres().get(k))
                    : Libelles.algorithme(modele.getTitres().get(k)));
            a.setPreferredSize(new Dimension(400, 200));
            a.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
            tableaux.add(a);
            affichages.add(a);
        }
        miseAJour = true;
        position.setMaximum(Math.max(1, modele.nombreEtapesMax()));
        position.setValue(0);
        miseAJour = false;
        cartes.show(zone, lecteurs.isEmpty() ? "vide" : "lecture");
        afficherPosition();
        afficherLecture();
        affichages.revalidate();
        affichages.repaint();
    }

    private void afficherPosition() {
        List<LecteurTrace> lecteurs = modele.getLecteurs();
        for (int k = 0; k < tableaux.size() && k < lecteurs.size(); k++) {
            int debut = modele.getDebut(k);
            int fin = modele.getFin(k);
            if (lecteurs.get(k).estTermine() || fin <= debut) {
                tableaux.get(k).effacerMarques();
            } else {
                tableaux.get(k).marquerOperations(debut, fin);
            }
            tableaux.get(k).repaint();
        }
        int p = modele.getPosition();
        miseAJour = true;
        position.setValue(p);
        miseAJour = false;
        StringBuilder texte = new StringBuilder("Op\u00e9ration " + Formats.entier(p) + " sur "
                + Formats.entier(modele.nombreEtapesMax()));
        if (lecteurs.size() == 2) {
            int a = lecteurs.get(0).nombreEtapes();
            int b = lecteurs.get(1).nombreEtapes();
            if (a != b && p >= Math.min(a, b)) {
                texte.append(" \u00b7 gagnant : ").append(Libelles.algorithme(modele.getTitres().get(a < b ? 0 : 1)));
            }
        }
        textePosition.setText(texte.toString());
        boolean termine = modele.estTermine();
        boutonSuivant.setEnabled(!termine);
        boutonFin.setEnabled(!termine);
        boutonDebut.setEnabled(p > 0);
        boutonPrecedent.setEnabled(p > 0);
    }

    private void afficherLecture() {
        boolean enLecture = modele.estEnLecture();
        boutonLecture.setText(enLecture ? "Pause" : modele.estTermine() && !modele.getLecteurs().isEmpty() ? "Revoir"
                : "Lecture");
        boutonLecture.setIcon(Icones.icone(enLecture ? Icones.Nom.PAUSE : Icones.Nom.LECTURE, 16, Color.WHITE));
    }

    private void afficherVitesse() {
        double v = modele.getVitesse();
        miseAJour = true;
        vitesse.setValue((int) Math.round(20 * Math.log10(v)));
        miseAJour = false;
        texteVitesse.setText(String.format(Locale.FRANCE, "%s op./s", Formats.entier(v)));
    }
}
