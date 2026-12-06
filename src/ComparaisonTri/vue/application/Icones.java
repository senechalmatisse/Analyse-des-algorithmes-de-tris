package ComparaisonTri.vue.application;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Icon;

/**
 * Icones vectorielles de l'application (dessinees, donc nettes a toutes les tailles et sans
 * fichier image a fournir).
 */
public final class Icones {

    /** Icones disponibles. */
    public enum Nom {
        /** Maison. */ ACCUEIL,
        /** Barres horizontales. */ COMPARER,
        /** Triangle de lecture dans un cercle. */ VOIR,
        /** Fiole. */ EXPERIMENTER,
        /** Courbe. */ RESULTATS,
        /** Livre. */ ALGORITHMES,
        /** Coche dans un cercle. */ VERIFIER,
        /** Page. */ DOCUMENT,
        /** Dossier. */ DOSSIER,
        /** Point d'interrogation. */ AIDE,
        /** Lecture. */ LECTURE,
        /** Pause. */ PAUSE,
        /** Retour au debut. */ DEBUT,
        /** Aller a la fin. */ FIN,
        /** Pas suivant. */ PAS_SUIVANT,
        /** Pas precedent. */ PAS_PRECEDENT,
        /** Haut-parleur. */ SON,
        /** Telechargement. */ EXPORTER,
        /** Croix. */ ANNULER,
        /** Coche. */ COCHE
    }

    private Icones() {
    }

    /**
     * @param nom     l'icone.
     * @param taille  taille en pixels.
     * @param couleur couleur du trait.
     * @return l'icone.
     */
    public static Icon icone(final Nom nom, final int taille, final Color couleur) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics graphique, int x, int y) {
                Graphics2D g = (Graphics2D) graphique.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g.translate(x, y);
                g.scale(taille / 24.0, taille / 24.0);
                g.setColor(couleur);
                g.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                dessiner(g, nom);
                g.dispose();
            }

            @Override
            public int getIconWidth() {
                return taille;
            }

            @Override
            public int getIconHeight() {
                return taille;
            }
        };
    }

    private static GeneralPath chemin(double... xy) {
        GeneralPath p = new GeneralPath();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) {
            p.lineTo(xy[i], xy[i + 1]);
        }
        return p;
    }

    private static GeneralPath triangle(double x, double y, double l, double h, boolean versDroite) {
        GeneralPath p = versDroite ? chemin(x, y, x + l, y + h / 2, x, y + h) : chemin(x + l, y, x, y + h / 2, x + l, y + h);
        p.closePath();
        return p;
    }

    private static void dessiner(Graphics2D g, Nom nom) {
        switch (nom) {
            case ACCUEIL:
                g.draw(chemin(3, 11, 12, 3.5, 21, 11));
                g.draw(chemin(5.5, 9.5, 5.5, 20, 18.5, 20, 18.5, 9.5));
                g.draw(chemin(10, 20, 10, 14, 14, 14, 14, 20));
                break;
            case COMPARER:
                g.draw(new Line2D.Double(4, 3.5, 4, 20.5));
                g.fill(new RoundRectangle2D.Double(6, 5, 13, 3.6, 2, 2));
                g.fill(new RoundRectangle2D.Double(6, 10.2, 8, 3.6, 2, 2));
                g.fill(new RoundRectangle2D.Double(6, 15.4, 15, 3.6, 2, 2));
                break;
            case VOIR:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.fill(triangle(10, 8, 6.5, 8, true));
                break;
            case EXPERIMENTER:
                g.draw(chemin(9.5, 3, 9.5, 9.5, 4.5, 19, 5, 20.5, 19, 20.5, 19.5, 19, 14.5, 9.5, 14.5, 3));
                g.draw(new Line2D.Double(8, 3, 16, 3));
                g.draw(new Line2D.Double(7, 15, 17, 15));
                break;
            case RESULTATS:
                g.draw(chemin(3.5, 3.5, 3.5, 20.5, 20.5, 20.5));
                g.draw(chemin(6.5, 16, 10.5, 11, 13.5, 13.5, 19.5, 6));
                break;
            case ALGORITHMES:
                g.draw(chemin(4, 5, 4, 19.5, 11, 19.5, 12, 20.5, 13, 19.5, 20, 19.5, 20, 5));
                g.draw(chemin(4, 5, 10.5, 5, 12, 6.5, 13.5, 5, 20, 5));
                g.draw(new Line2D.Double(12, 6.5, 12, 19));
                break;
            case VERIFIER:
            case COCHE:
                if (nom == Nom.VERIFIER) {
                    g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                }
                g.setStroke(new BasicStroke(2.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(chemin(7.5, 12.5, 10.5, 15.5, 16.5, 9));
                break;
            case DOCUMENT:
                g.draw(chemin(14, 3, 6, 3, 6, 21, 18, 21, 18, 7, 14, 3, 14, 7, 18, 7));
                g.draw(new Line2D.Double(9, 12, 15, 12));
                g.draw(new Line2D.Double(9, 16, 15, 16));
                break;
            case DOSSIER:
                g.draw(chemin(3, 6, 9, 6, 11, 8, 21, 8, 21, 19, 3, 19, 3, 6));
                break;
            case AIDE:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                GeneralPath q = new GeneralPath();
                q.moveTo(9.3, 9.5);
                q.curveTo(9.3, 6.5, 14.8, 6.5, 14.8, 9.5);
                q.curveTo(14.8, 11.5, 12, 11.8, 12, 14);
                g.draw(q);
                g.fill(new Ellipse2D.Double(10.9, 16, 2.2, 2.2));
                break;
            case LECTURE:
                g.fill(triangle(7, 5, 12, 14, true));
                break;
            case PAUSE:
                g.fill(new RoundRectangle2D.Double(6.5, 5, 4, 14, 1.5, 1.5));
                g.fill(new RoundRectangle2D.Double(13.5, 5, 4, 14, 1.5, 1.5));
                break;
            case DEBUT:
                g.fill(new RoundRectangle2D.Double(5, 6, 2.6, 12, 1, 1));
                g.fill(triangle(8.5, 6, 10, 12, false));
                break;
            case FIN:
                g.fill(triangle(5.5, 6, 10, 12, true));
                g.fill(new RoundRectangle2D.Double(16.4, 6, 2.6, 12, 1, 1));
                break;
            case PAS_SUIVANT:
                g.fill(triangle(6, 7, 8, 10, true));
                g.fill(triangle(12.5, 7, 8, 10, true));
                break;
            case PAS_PRECEDENT:
                g.fill(triangle(3.5, 7, 8, 10, false));
                g.fill(triangle(10, 7, 8, 10, false));
                break;
            case SON:
                GeneralPath hp = chemin(4, 9.5, 8, 9.5, 13, 5, 13, 19, 8, 14.5, 4, 14.5);
                hp.closePath();
                g.draw(hp);
                g.draw(new java.awt.geom.Arc2D.Double(11, 8, 7, 8, -55, 110, java.awt.geom.Arc2D.OPEN));
                g.draw(new java.awt.geom.Arc2D.Double(11, 5, 10, 14, -55, 110, java.awt.geom.Arc2D.OPEN));
                break;
            case EXPORTER:
                g.draw(new Line2D.Double(12, 3.5, 12, 15));
                g.draw(chemin(7.5, 10.5, 12, 15, 16.5, 10.5));
                g.draw(chemin(4.5, 16, 4.5, 20, 19.5, 20, 19.5, 16));
                break;
            case ANNULER:
                g.draw(new Line2D.Double(6.5, 6.5, 17.5, 17.5));
                g.draw(new Line2D.Double(17.5, 6.5, 6.5, 17.5));
                break;
            default:
                break;
        }
    }
}
