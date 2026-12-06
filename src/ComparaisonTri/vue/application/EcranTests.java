package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.ModeleTests;
import ComparaisonTri.modele.application.ResultatTest;

/**
 * Ecran "Verifier" : execution des tests automatiques et compte rendu.
 */
public final class EcranTests extends Ecran {

    private static final long serialVersionUID = 1L;

    private final ModeleTests modele;
    private final Bouton lancer = new Bouton("Lancer les tests", Icones.icone(Icones.Nom.VERIFIER, 18, Color.WHITE),
            Bouton.Style.PRINCIPAL);
    private final BarreProgression progression = new BarreProgression(520);
    private final JLabel bilan = Theme.sousTitre(" ");
    private final Lignes lignes = new Lignes();
    private final TableauNombres tableau;
    private final JTextArea detail = new JTextArea(4, 40);

    /** @param modele le modele observe. */
    public EcranTests(ModeleTests modele) {
        super("V\u00e9rifier le programme",
                "Des tests automatiques contr\u00f4lent que chaque partie du programme fait bien ce qu'elle doit faire.");
        this.modele = modele;
        tableau = new TableauNombres(lignes);

        JPanel haut = Theme.carte(null);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.add(Theme.paragraphe("Ces tests v\u00e9rifient notamment que les 20 algorithmes trient correctement des "
                + "tableaux de toutes sortes (vides, d\u00e9j\u00e0 tri\u00e9s, \u00e0 l'envers, avec doublons\u2026), que les comparaisons et les "
                + "acc\u00e8s sont compt\u00e9s exactement, et que le g\u00e9n\u00e9rateur produit bien le d\u00e9sordre demand\u00e9. Ils durent "
                + "quelques secondes.", 760, Theme.ENCRE));
        haut.add(Box.createVerticalStrut(12));
        JPanel ligne = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        ligne.add(lancer);
        ligne.add(Box.createHorizontalStrut(18));
        ligne.add(bilan);
        haut.add(ligne);
        haut.add(Box.createVerticalStrut(8));
        progression.setAlignmentX(LEFT_ALIGNMENT);
        progression.setAfficherFin(false);
        haut.add(progression);

        tableau.getColumnModel().getColumn(0).setPreferredWidth(220);
        tableau.getColumnModel().getColumn(1).setPreferredWidth(440);
        tableau.getColumnModel().getColumn(2).setPreferredWidth(90);
        tableau.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valeur, boolean choisi, boolean focus,
                                                           int l, int c) {
                JLabel e = (JLabel) super.getTableCellRendererComponent(t, valeur, choisi, focus, l, c);
                boolean ok = "\u2713 r\u00e9ussi".equals(valeur);
                if (!choisi) {
                    e.setForeground(ok ? Theme.SUCCES : Theme.ERREUR);
                }
                e.setFont(e.getFont().deriveFont(java.awt.Font.BOLD));
                return e;
            }
        });
        tableau.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableau.getSelectionModel().addListSelectionListener(e -> {
            int v = tableau.getSelectedRow();
            if (v >= 0) {
                ResultatTest r = modele.getResultats().get(tableau.convertRowIndexToModel(v));
                detail.setText(r.estReussi() ? "Test r\u00e9ussi en " + Formats.significatif(r.getDureeSecondes()) + " s."
                        : r.getMessage());
                detail.setCaretPosition(0);
            }
        });
        detail.setEditable(false);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        javax.swing.JScrollPane sd = Theme.defilementBorde(detail);
        sd.setPreferredSize(new Dimension(400, 80));

        JPanel bas = Theme.transparent(new BorderLayout(0, 6));
        bas.add(Theme.defilementBorde(tableau), BorderLayout.CENTER);
        JPanel det = Theme.transparent(new BorderLayout(0, 4));
        det.add(Theme.legende("D\u00e9tail du test s\u00e9lectionn\u00e9"), BorderLayout.NORTH);
        det.add(sd, BorderLayout.CENTER);
        bas.add(det, BorderLayout.SOUTH);

        JPanel contenu = Theme.transparent(new BorderLayout(0, 14));
        contenu.add(haut, BorderLayout.NORTH);
        contenu.add(bas, BorderLayout.CENTER);
        setContenu(contenu);

        modele.ajouterEcouteur(e -> {
            if ("test".equals(e.getPropertyName()) || "resultats".equals(e.getPropertyName())) {
                lignes.fireTableDataChanged();
            }
            actualiser();
        });
        progression.lier(modele);
        actualiser();
    }

    /** @param action appelee quand l'utilisateur lance les tests. */
    public void surLancement(Runnable action) {
        lancer.addActionListener(e -> action.run());
    }

    /** @param action appelee quand l'utilisateur annule les tests. */
    public void surAnnulation(Runnable action) {
        progression.surAnnulation(e -> action.run());
    }

    private void actualiser() {
        boolean enCours = modele.getEtat().estEnCours();
        lancer.setEnabled(!enCours);
        lancer.setText(enCours ? "Tests en cours\u2026" : modele.getResultats().isEmpty() ? "Lancer les tests"
                : "Relancer les tests");
        int total = modele.getResultats().size();
        int echecs = modele.nombreEchecs();
        if (modele.getEtat() == EtatTache.TERMINE) {
            bilan.setForeground(echecs == 0 ? Theme.SUCCES : Theme.ERREUR);
            bilan.setText(echecs == 0 ? "\u2713 Les " + total + " tests sont r\u00e9ussis : le programme fonctionne."
                    : "\u2717 " + echecs + " test(s) en \u00e9chec sur " + total + ".");
        } else {
            bilan.setText(" ");
        }
    }

    /** Lignes du tableau des tests. */
    private final class Lignes extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] colonnes = {"Partie v\u00e9rifi\u00e9e", "Test", "R\u00e9sultat", "Dur\u00e9e (s)"};

        @Override
        public int getRowCount() {
            return modele.getResultats().size();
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
        public Class<?> getColumnClass(int c) {
            return c == 3 ? Double.class : String.class;
        }

        @Override
        public Object getValueAt(int ligne, int c) {
            ResultatTest r = modele.getResultats().get(ligne);
            switch (c) {
                case 0: return r.getGroupe();
                case 1: return r.getNom();
                case 2: return r.estReussi() ? "\u2713 r\u00e9ussi" : "\u2717 \u00e9chec";
                default: return r.getDureeSecondes();
            }
        }
    }
}
