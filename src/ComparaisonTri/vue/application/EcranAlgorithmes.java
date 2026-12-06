package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.FicheAlgorithme;
import ComparaisonTri.modele.algosTris.Tri;

/**
 * Ecran "Algorithmes" : fiche de chaque algorithme (principe, complexites, proprietes) et
 * tableau recapitulatif.
 */
public final class EcranAlgorithmes extends Ecran {

    private static final long serialVersionUID = 1L;

    private final List<Tri> catalogue = CatalogueTris.tous();
    private final DefaultListModel<Tri> elements = new DefaultListModel<>();
    private final JList<Tri> liste = new JList<>(elements);
    private final JTextField recherche = new JTextField();
    private final JPanel fiche = Theme.carte(new BorderLayout());
    private Consumer<String> ecouteurVoir = a -> { };
    private Consumer<String> ecouteurComparer = a -> { };

    /** Construit l'ecran. */
    public EcranAlgorithmes() {
        super("Les 20 algorithmes de tri",
                "Principe, complexit\u00e9 et propri\u00e9t\u00e9s de chaque algorithme \u00e9tudi\u00e9 dans le projet.");
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Fiches", ongletFiches());
        onglets.addTab("Tableau r\u00e9capitulatif", ongletTableau());
        setContenu(onglets);
        filtrer();
        liste.setSelectedIndex(0);
    }

    private JComponent ongletFiches() {
        recherche.setToolTipText("Tapez une partie du nom pour filtrer la liste");
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrer();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrer();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrer();
            }
        });
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styliser(liste);
        liste.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> l, Object valeur, int index, boolean choisi,
                                                          boolean focus) {
                Tri t = (Tri) valeur;
                String couleur = "#5F6368";
                JLabel e = (JLabel) super.getListCellRendererComponent(l, "<html><b>" + t.getFiche().getNomAffiche()
                        + "</b><br><span style='color:" + couleur + "'>" + t.getFiche().getFamille().getLibelle()
                        + "</span></html>", index, choisi, focus);
                e.setBorder(Theme.marges(5, 10, 5, 10));
                return e;
            }
        });
        liste.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && liste.getSelectedValue() != null) {
                afficherFiche(liste.getSelectedValue());
            }
        });
        JPanel gauche = Theme.transparent(new BorderLayout(0, 6));
        JPanel champ = Theme.transparent(new BorderLayout(6, 0));
        champ.add(Theme.texte("Rechercher"), BorderLayout.WEST);
        champ.add(recherche, BorderLayout.CENTER);
        gauche.add(champ, BorderLayout.NORTH);
        gauche.add(Theme.defilementBorde(liste), BorderLayout.CENTER);
        gauche.setPreferredSize(new Dimension(280, 100));

        JPanel onglet = new JPanel(new BorderLayout(16, 0));
        onglet.setBackground(Theme.FOND);
        onglet.setBorder(Theme.marges(12, 0, 0, 0));
        onglet.add(gauche, BorderLayout.WEST);
        JPanel droite = Theme.transparent(new BorderLayout());
        droite.add(fiche, BorderLayout.NORTH);
        onglet.add(defilement(droite), BorderLayout.CENTER);
        return onglet;
    }

    private JComponent ongletTableau() {
        AbstractTableModel modele = new AbstractTableModel() {
            private static final long serialVersionUID = 1L;
            private final String[] colonnes = {"Algorithme", "Famille", "Meilleur cas", "Cas moyen", "Pire cas",
                "M\u00e9moire", "Stable", "En place", "Adaptatif"};

            @Override
            public int getRowCount() {
                return catalogue.size();
            }

            @Override
            public int getColumnCount() {
                return colonnes.length;
            }

            @Override
            public String getColumnName(int c) {
                return colonnes[c];
            }

            @Override
            public Object getValueAt(int ligne, int c) {
                FicheAlgorithme f = catalogue.get(ligne).getFiche();
                switch (c) {
                    case 0: return f.getNomAffiche();
                    case 1: return f.getFamille().getLibelle();
                    case 2: return Theme.complexite(f.getMeilleurCas());
                    case 3: return Theme.complexite(f.getCasMoyen());
                    case 4: return Theme.complexite(f.getPireCas());
                    case 5: return Theme.complexite(f.getMemoire());
                    case 6: return f.estStable() ? "oui" : "non";
                    case 7: return f.estEnPlace() ? "oui" : "non";
                    default: return f.estAdaptatif() ? "oui" : "non";
                }
            }
        };
        TableauNombres t = new TableauNombres(modele);
        t.getColumnModel().getColumn(0).setPreferredWidth(190);
        t.getColumnModel().getColumn(1).setPreferredWidth(170);
        JPanel onglet = new JPanel(new BorderLayout(0, 8));
        onglet.setBackground(Theme.SURFACE);
        onglet.setBorder(Theme.marges(12, 12, 12, 12));
        onglet.add(Theme.defilementBorde(t), BorderLayout.CENTER);
        onglet.add(Theme.legende("Stable : deux \u00e9l\u00e9ments \u00e9gaux restent dans le m\u00eame ordre. En place : m\u00e9moire "
                + "suppl\u00e9mentaire r\u00e9duite. Adaptatif : plus rapide quand le tableau est presque tri\u00e9. Cliquez sur un titre de "
                + "colonne pour trier."), BorderLayout.SOUTH);
        return onglet;
    }

    private void filtrer() {
        String texte = recherche.getText().trim().toLowerCase(Theme.LANGUE);
        Tri choisi = liste.getSelectedValue();
        elements.clear();
        for (Tri t : catalogue) {
            String nom = (t.getFiche().getNomAffiche() + " " + t.getNomAlgo() + " " + t.getFiche().getFamille().getLibelle())
                    .toLowerCase(Theme.LANGUE);
            if (texte.isEmpty() || nom.contains(texte)) {
                elements.addElement(t);
            }
        }
        if (choisi != null && elements.contains(choisi)) {
            liste.setSelectedValue(choisi, true);
        } else if (!elements.isEmpty()) {
            liste.setSelectedIndex(0);
        }
    }

    private void afficherFiche(final Tri tri) {
        FicheAlgorithme f = tri.getFiche();
        fiche.removeAll();
        JPanel p = Theme.transparent(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Theme.titre(f.getNomAffiche()));
        p.add(Box.createVerticalStrut(2));
        p.add(Theme.legende(f.getFamille().getLibelle()));
        p.add(Box.createVerticalStrut(12));

        JPanel badges = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badges.add(badge("Stable", f.estStable()));
        badges.add(badge("En place", f.estEnPlace()));
        badges.add(badge("Adaptatif", f.estAdaptatif()));
        badges.add(badge("Par comparaisons", f.estComparatif()));
        p.add(badges);
        p.add(Box.createVerticalStrut(14));

        p.add(Theme.paragraphe(f.getDescription(), 620, Theme.ENCRE));
        p.add(Box.createVerticalStrut(16));

        JPanel complexites = Theme.transparent(new GridBagLayout());
        String[][] lignes = {{"Meilleur cas", f.getMeilleurCas()}, {"Cas moyen", f.getCasMoyen()},
            {"Pire cas", f.getPireCas()}, {"M\u00e9moire suppl\u00e9mentaire", f.getMemoire()}};
        for (int i = 0; i < lignes.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.gridx = 0;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(3, 0, 3, 24);
            complexites.add(Theme.legende(lignes[i][0]), c);
            c.gridx = 1;
            JLabel v = Theme.texte(Theme.complexite(lignes[i][1]));
            v.setFont(Theme.police(java.awt.Font.BOLD, 14));
            complexites.add(v, c);
            c.gridx = 2;
            c.weightx = 1;
            complexites.add(Box.createHorizontalStrut(1), c);
        }
        complexites.setAlignmentX(LEFT_ALIGNMENT);
        p.add(Theme.sousTitre("Complexit\u00e9"));
        p.add(Box.createVerticalStrut(6));
        p.add(complexites);
        p.add(Box.createVerticalStrut(6));
        p.add(Theme.legende("n = nombre d'\u00e9l\u00e9ments \u00e0 trier. O(n\u00b2) devient vite tr\u00e8s lent : 10 fois plus d'\u00e9l\u00e9ments, "
                + "100 fois plus d'op\u00e9rations."));
        p.add(Box.createVerticalStrut(18));

        JPanel boutons = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        Bouton voir = new Bouton("Voir en action", Icones.icone(Icones.Nom.VOIR, 18, Color.WHITE), Bouton.Style.PRINCIPAL);
        voir.addActionListener(e -> ecouteurVoir.accept(tri.getNomAlgo()));
        Bouton comparer = new Bouton("Le comparer aux autres", Icones.icone(Icones.Nom.COMPARER, 16, Theme.ENCRE),
                Bouton.Style.SECONDAIRE);
        comparer.addActionListener(e -> ecouteurComparer.accept(tri.getNomAlgo()));
        boutons.add(voir);
        boutons.add(Box.createHorizontalStrut(10));
        boutons.add(comparer);
        p.add(boutons);

        fiche.add(p, BorderLayout.CENTER);
        fiche.revalidate();
        fiche.repaint();
    }

    private static JComponent badge(String texte, boolean vrai) {
        JLabel l = new JLabel((vrai ? "\u2713 " : "\u2717 ") + texte);
        l.setFont(Theme.police(java.awt.Font.BOLD, 12));
        l.setForeground(vrai ? Theme.SUCCES : Theme.ENCRE_SECONDAIRE);
        l.setOpaque(true);
        l.setBackground(vrai ? new Color(0xE6F4EA) : new Color(0xF1F3F4));
        l.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        l.setToolTipText(vrai ? texte + " : oui" : texte + " : non");
        JPanel marge = Theme.transparent(new BorderLayout());
        marge.setBorder(Theme.marges(0, 0, 0, 8));
        marge.add(l);
        return marge;
    }

    /** @param ecouteur appele avec l'algorithme a voir en action. */
    public void surVoir(Consumer<String> ecouteur) {
        this.ecouteurVoir = ecouteur;
    }

    /** @param ecouteur appele avec l'algorithme a comparer. */
    public void surComparer(Consumer<String> ecouteur) {
        this.ecouteurComparer = ecouteur;
    }

    /** @param identifiant l'algorithme dont la fiche doit etre affichee. */
    public void montrer(String identifiant) {
        recherche.setText("");
        for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).getNomAlgo().equals(identifiant)) {
                liste.setSelectedIndex(i);
                liste.ensureIndexIsVisible(i);
            }
        }
    }

    /** @return les identifiants des algorithmes affiches dans la liste (pour les tests). */
    List<String> identifiantsAffiches() {
        List<String> l = new ArrayList<>();
        for (int i = 0; i < elements.size(); i++) {
            l.add(elements.get(i).getNomAlgo());
        }
        return l;
    }
}
