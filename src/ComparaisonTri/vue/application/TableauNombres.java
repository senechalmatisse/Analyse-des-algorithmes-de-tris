package ComparaisonTri.vue.application;

import java.awt.Component;
import java.util.Comparator;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/**
 * Tableau de donnees : nombres alignes a droite et formates a la francaise, tri par colonne.
 */
public final class TableauNombres extends JTable {

    private static final long serialVersionUID = 1L;

    /** @param modele le modele du tableau. */
    public TableauNombres(TableModel modele) {
        super(modele);
        setRowHeight(26);
        Theme.styliser(this);
        setFillsViewportHeight(true);
        setShowGrid(false);
        setIntercellSpacing(new java.awt.Dimension(0, 0));
        getTableHeader().setReorderingAllowed(false);
        setAutoCreateRowSorter(false);
        TableRowSorter<TableModel> tri = new TableRowSorter<>(modele);
        for (int c = 0; c < modele.getColumnCount(); c++) {
            if (Number.class.isAssignableFrom(modele.getColumnClass(c))) {
                tri.setComparator(c, (Comparator<Number>) (a, b) -> Double.compare(a.doubleValue(), b.doubleValue()));
            }
        }
        setRowSorter(tri);
        setDefaultRenderer(Double.class, new Rendu());
        setDefaultRenderer(Integer.class, new Rendu());
        setDefaultRenderer(Long.class, new Rendu());
    }

    /** Rendu des nombres. */
    private static final class Rendu extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean choisi, boolean focus,
                                                       int ligne, int colonne) {
            String texte;
            if (valeur instanceof Double) {
                double v = (Double) valeur;
                texte = Double.isNaN(v) ? "\u2014" : v == Math.rint(v) && Math.abs(v) >= 1 ? Formats.entier(v)
                        : Formats.significatif(v);
            } else if (valeur instanceof Number) {
                texte = Formats.entier(((Number) valeur).doubleValue());
            } else {
                texte = valeur == null ? "" : valeur.toString();
            }
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, texte, choisi, focus, ligne, colonne);
            l.setHorizontalAlignment(SwingConstants.RIGHT);
            l.setBorder(Theme.marges(0, 8, 0, 10));
            return l;
        }
    }
}
