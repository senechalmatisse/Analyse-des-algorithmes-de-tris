package ComparaisonTri.vue.application;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import ComparaisonTri.modele.application.ParametresTableau;
import ComparaisonTri.modele.application.ScenarioDonnees;
import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.RepartitionDesordre;
import ComparaisonTri.vue.application.graphiques.ApercuTableau;

/**
 * Formulaire de choix des donnees a trier : scenario predefini ou reglage libre de la taille,
 * de la quantite, de la repartition et de la forme du desordre, avec un apercu.
 * <p>Vue reutilisee par les ecrans Comparer, Voir un tri et Experimenter. Elle signale chaque
 * modification ; le controleur calcule l'apercu et lit les parametres.</p>
 */
public final class PanneauParametres extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int LARGEUR = 270;
    /** Au-dela, l'apercu est calcule sur un tableau plus petit (meme desordre). */
    private static final int APERCU_MAX = 20_000;

    private final JComboBox<ScenarioDonnees> scenario = new JComboBox<>(ScenarioDonnees.values());
    private final JSpinner taille;
    private final JSlider quantite = new JSlider(0, 100, 10);
    private final JSpinner quantiteChiffre = new JSpinner(new SpinnerNumberModel(10, 0, 100, 1));
    private final JComboBox<RepartitionDesordre> repartition = new JComboBox<>(RepartitionDesordre.values());
    private final JComboBox<FormeDesordre> forme = new JComboBox<>(FormeDesordre.values());
    private final JSpinner graine = new JSpinner(new SpinnerNumberModel(42, 0, Integer.MAX_VALUE, 1));
    private final Bouton nouveauTirage = new Bouton("Autre tirage", Bouton.Style.DISCRET);
    private final ApercuTableau apercu = new ApercuTableau();
    private final JLabel explication = Theme.legende("");
    private final boolean avecQuantite;
    private final List<Runnable> ecouteurs = new ArrayList<>();
    private boolean miseAJour;

    /**
     * @param tailleDefaut nombre d'elements propose.
     * @param tailleMax    nombre d'elements maximal.
     * @param avecQuantite faux pour masquer la quantite de desordre (quand c'est elle qui varie).
     */
    public PanneauParametres(int tailleDefaut, int tailleMax, boolean avecQuantite) {
        super(new GridBagLayout());
        this.avecQuantite = avecQuantite;
        setOpaque(false);
        taille = new JSpinner(new SpinnerNumberModel(tailleDefaut, 2, tailleMax, tailleDefaut >= 1000 ? 1000 : 10));
        taille.setEditor(new JSpinner.NumberEditor(taille, "#0"));
        graine.setEditor(new JSpinner.NumberEditor(graine, "#0"));

        scenario.setSelectedItem(ScenarioDonnees.PRESQUE_TRIE);
        repartition.setRenderer(rendu(true));
        forme.setRenderer(rendu(false));
        quantite.setMajorTickSpacing(25);
        quantite.setPaintTicks(true);
        Hashtable<Integer, JComponent> etiquettes = new Hashtable<>();
        for (int v = 0; v <= 100; v += 25) {
            etiquettes.put(v, Theme.legende(v + " %"));
        }
        quantite.setLabelTable(etiquettes);
        quantite.setPaintLabels(true);
        quantite.setOpaque(false);

        scenario.setToolTipText("Choisissez un type de donn\u00e9es courant, ou \u00ab Personnalis\u00e9 \u00bb pour tout r\u00e9gler vous-m\u00eame.");
        taille.setToolTipText("Nombre de valeurs dans le tableau \u00e0 trier (de 2 \u00e0 " + Formats.entier(tailleMax) + ").");
        quantite.setToolTipText("Pourcentage des \u00e9l\u00e9ments qui ne sont pas \u00e0 leur place.");
        repartition.setToolTipText("O\u00f9 se trouvent les \u00e9l\u00e9ments d\u00e9sordonn\u00e9s.");
        forme.setToolTipText("Comment les \u00e9l\u00e9ments choisis sont d\u00e9sordonn\u00e9s.");
        graine.setToolTipText("Avec la m\u00eame graine, on obtient toujours exactement le m\u00eame tableau.");
        nouveauTirage.setToolTipText("Tirer un autre tableau avec le m\u00eame d\u00e9sordre.");

        int ligne = 0;
        ligne = ajouter("Type de donn\u00e9es", scenario, ligne);
        ligne = ajouter("Nombre d'\u00e9l\u00e9ments", taille, ligne);
        if (avecQuantite) {
            JPanel q = Theme.transparent(new java.awt.BorderLayout(8, 0));
            q.add(quantite, java.awt.BorderLayout.CENTER);
            q.add(quantiteChiffre, java.awt.BorderLayout.EAST);
            ligne = ajouter("Quantit\u00e9 de d\u00e9sordre (% des \u00e9l\u00e9ments)", q, ligne);
        }
        ligne = ajouter("R\u00e9partition du d\u00e9sordre", repartition, ligne);
        ligne = ajouter("Forme du d\u00e9sordre", forme, ligne);
        JPanel g = Theme.transparent(new java.awt.BorderLayout(8, 0));
        g.add(graine, java.awt.BorderLayout.CENTER);
        g.add(nouveauTirage, java.awt.BorderLayout.EAST);
        ligne = ajouter("Graine du tirage", g, ligne);

        apercu.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        GridBagConstraints c = contraintes(ligne++);
        c.insets = new Insets(12, 0, 2, 0);
        add(Theme.legende("Aper\u00e7u du tableau \u00e0 trier"), c);
        c = contraintes(ligne++);
        add(apercu, c);
        c = contraintes(ligne++);
        c.insets = new Insets(6, 0, 0, 0);
        add(explication, c);
        // l'espace en trop va en bas (et non au-dessus du formulaire)
        c = contraintes(ligne);
        c.weighty = 1;
        add(javax.swing.Box.createVerticalGlue(), c);

        appliquerScenario();
        brancher();
    }

    private static GridBagConstraints contraintes(int ligne) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = ligne;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        return c;
    }

    private int ajouter(String libelle, JComponent champ, int ligne) {
        champ.setMinimumSize(new Dimension(60, champ.getPreferredSize().height));
        champ.setPreferredSize(new Dimension(120, champ.getPreferredSize().height));
        GridBagConstraints c = contraintes(ligne);
        c.insets = new Insets(ligne == 0 ? 0 : 10, 0, 3, 0);
        JLabel l = Theme.texte(libelle);
        l.setLabelFor(champ);
        add(l, c);
        c = contraintes(ligne + 1);
        add(champ, c);
        return ligne + 2;
    }

    private static DefaultListCellRenderer rendu(final boolean estRepartition) {
        return new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index, boolean choisi,
                                                          boolean focus) {
                Object texte = valeur;
                if (valeur instanceof RepartitionDesordre && estRepartition) {
                    texte = Libelles.repartition((RepartitionDesordre) valeur);
                } else if (valeur instanceof FormeDesordre) {
                    texte = Libelles.forme((FormeDesordre) valeur);
                }
                return super.getListCellRendererComponent(liste, texte, index, choisi, focus);
            }
        };
    }

    private void brancher() {
        scenario.addActionListener(e -> {
            if (!miseAJour) {
                appliquerScenario();
                signaler();
            }
        });
        quantite.addChangeListener(e -> {
            if (!miseAJour) {
                miseAJour = true;
                quantiteChiffre.setValue(quantite.getValue());
                miseAJour = false;
                if (!quantite.getValueIsAdjusting()) {
                    passerEnPersonnalise();
                }
                signaler();
            }
        });
        quantiteChiffre.addChangeListener(e -> {
            if (!miseAJour) {
                miseAJour = true;
                quantite.setValue((Integer) quantiteChiffre.getValue());
                miseAJour = false;
                passerEnPersonnalise();
                signaler();
            }
        });
        repartition.addActionListener(e -> {
            if (!miseAJour) {
                passerEnPersonnalise();
                signaler();
            }
        });
        forme.addActionListener(e -> {
            if (!miseAJour) {
                passerEnPersonnalise();
                signaler();
            }
        });
        taille.addChangeListener(e -> signaler());
        graine.addChangeListener(e -> signaler());
        nouveauTirage.addActionListener(e -> graine.setValue((int) (Math.random() * 1_000_000)));
    }

    private void appliquerScenario() {
        ScenarioDonnees s = (ScenarioDonnees) scenario.getSelectedItem();
        if (s == null || s.estPersonnalise()) {
            return;
        }
        miseAJour = true;
        quantite.setValue(s.getQuantite());
        quantiteChiffre.setValue(s.getQuantite());
        repartition.setSelectedItem(s.getRepartition());
        forme.setSelectedItem(s.getForme());
        miseAJour = false;
    }

    private void passerEnPersonnalise() {
        ScenarioDonnees s = (ScenarioDonnees) scenario.getSelectedItem();
        if (s != null && !s.estPersonnalise()) {
            boolean identique = s.getQuantite() == quantite.getValue() && s.getRepartition() == repartition.getSelectedItem()
                    && s.getForme() == forme.getSelectedItem();
            if (!identique) {
                miseAJour = true;
                scenario.setSelectedItem(ScenarioDonnees.PERSONNALISE);
                miseAJour = false;
            }
        }
    }

    private void signaler() {
        mettreAJourExplication();
        for (Runnable r : ecouteurs) {
            r.run();
        }
    }

    private void mettreAJourExplication() {
        FormeDesordre f = (FormeDesordre) forme.getSelectedItem();
        RepartitionDesordre r = (RepartitionDesordre) repartition.getSelectedItem();
        String texte;
        if (avecQuantite && quantite.getValue() == 0) {
            texte = "Tableau d\u00e9j\u00e0 tri\u00e9 : aucun \u00e9l\u00e9ment n'est d\u00e9plac\u00e9.";
        } else {
            texte = (avecQuantite ? quantite.getValue() + " % des \u00e9l\u00e9ments sont concern\u00e9s, " : "\u00c9l\u00e9ments concern\u00e9s : ")
                    + Libelles.repartition(r).toLowerCase(Theme.LANGUE) + ". " + Libelles.explicationForme(f);
        }
        explication.setText(Theme.html(texte, LARGEUR));
    }

    /**
     * Choisit un type de donnees predefini.
     *
     * @param s le scenario.
     */
    public void choisirScenario(ScenarioDonnees s) {
        scenario.setSelectedItem(s);
    }

    /**
     * Abonne un ecouteur aux modifications du formulaire.
     *
     * @param ecouteur appele apres chaque modification.
     */
    public void surModification(Runnable ecouteur) {
        ecouteurs.add(ecouteur);
    }

    /**
     * Lit les parametres saisis.
     *
     * @return les parametres.
     * @throws IllegalArgumentException si la saisie est invalide (message destine a l'utilisateur).
     */
    public ParametresTableau lire() {
        try {
            taille.commitEdit();
            graine.commitEdit();
            quantiteChiffre.commitEdit();
        } catch (ParseException e) {
            throw new IllegalArgumentException("Un des nombres saisis n'est pas valide : corrigez-le puis recommencez.");
        }
        return new ParametresTableau((Integer) taille.getValue(), avecQuantite ? quantite.getValue() : 0,
                (RepartitionDesordre) repartition.getSelectedItem(), (FormeDesordre) forme.getSelectedItem(),
                ((Integer) graine.getValue()).longValue());
    }

    /**
     * Lit les parametres sans erreur possible (pour l'apercu) : une saisie en cours non valide est ignoree.
     *
     * @return les parametres.
     */
    public ParametresTableau lireApercu() {
        int n = Math.min(APERCU_MAX, (Integer) taille.getValue());
        return new ParametresTableau(n, avecQuantite ? quantite.getValue() : 50,
                (RepartitionDesordre) repartition.getSelectedItem(), (FormeDesordre) forme.getSelectedItem(),
                ((Integer) graine.getValue()).longValue());
    }

    /**
     * Affiche des parametres dans le formulaire.
     *
     * @param p les parametres.
     */
    public void ecrire(ParametresTableau p) {
        miseAJour = true;
        SpinnerNumberModel modele = (SpinnerNumberModel) taille.getModel();
        int max = ((Number) modele.getMaximum()).intValue();
        taille.setValue(Math.max(2, Math.min(max, p.getTaille())));
        quantite.setValue(p.getQuantite());
        quantiteChiffre.setValue(p.getQuantite());
        repartition.setSelectedItem(p.getRepartition());
        forme.setSelectedItem(p.getForme());
        graine.setValue((int) Math.min(Integer.MAX_VALUE, p.getGraine()));
        scenario.setSelectedItem(ScenarioDonnees.PERSONNALISE);
        miseAJour = false;
        for (ScenarioDonnees s : ScenarioDonnees.values()) {
            if (!s.estPersonnalise() && s.getQuantite() == p.getQuantite() && s.getRepartition() == p.getRepartition()
                    && s.getForme() == p.getForme()) {
                miseAJour = true;
                scenario.setSelectedItem(s);
                miseAJour = false;
                break;
            }
        }
        signaler();
    }

    /** @param tableau le tableau d'apercu, calcule par le controleur. */
    public void afficherApercu(int[] tableau) {
        apercu.setTableau(tableau);
    }

    /** @param actif faux pour empecher les modifications (pendant un calcul). */
    public void setActif(boolean actif) {
        for (Component c : new Component[]{scenario, taille, quantite, quantiteChiffre, repartition, forme, graine,
            nouveauTirage}) {
            c.setEnabled(actif);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(LARGEUR, d.height);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(200, super.getPreferredSize().height);
    }
}
