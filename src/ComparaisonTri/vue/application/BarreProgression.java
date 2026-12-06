package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.ModeleTache;
import ComparaisonTri.vue.application.graphiques.BarreAvancement;

/**
 * Avancement d'une tache longue : barre, etape en cours, temps restant et bouton Annuler.
 * <p>Vue liee a un {@link ModeleTache} : elle se met a jour d'elle-meme quand il change.</p>
 */
public final class BarreProgression extends JPanel {

    private static final long serialVersionUID = 1L;

    private final BarreAvancement barre = new BarreAvancement();
    private final JLabel message = Theme.texte(" ");
    private final JLabel temps = Theme.legende(" ");
    private final Bouton annuler = new Bouton("Annuler", Icones.icone(Icones.Nom.ANNULER, 14, Theme.ENCRE),
            Bouton.Style.SECONDAIRE);
    private final int largeurTexte;
    private boolean afficherFin = true;
    private ModeleTache modele;

    /** @param largeurTexte largeur maximale du message, en pixels. */
    public BarreProgression(int largeurTexte) {
        super(new BorderLayout(0, 6));
        this.largeurTexte = largeurTexte;
        setOpaque(false);
        JPanel ligne = Theme.transparent(new BorderLayout(10, 0));
        ligne.add(barre, BorderLayout.CENTER);
        ligne.add(annuler, BorderLayout.EAST);
        JPanel textes = Theme.transparent(null);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        textes.add(message);
        textes.add(Box.createVerticalStrut(2));
        textes.add(temps);
        add(ligne, BorderLayout.NORTH);
        add(textes, BorderLayout.CENTER);
        annuler.setToolTipText("Arr\u00eater le calcul en cours");
        setVisible(false);
    }

    /**
     * Lie la barre a un modele de tache.
     *
     * @param tache le modele observe.
     */
    public void lier(ModeleTache tache) {
        this.modele = tache;
        tache.ajouterEcouteur(e -> mettreAJour());
        mettreAJour();
    }

    /** @param oui faux pour masquer la barre une fois la tache terminee (l'ecran affiche lui-meme le bilan). */
    public void setAfficherFin(boolean oui) {
        this.afficherFin = oui;
        if (modele != null) {
            mettreAJour();
        }
    }

    /** @param ecouteur appele quand l'utilisateur clique sur Annuler. */
    public void surAnnulation(ActionListener ecouteur) {
        annuler.addActionListener(ecouteur);
    }

    private void mettreAJour() {
        EtatTache etat = modele.getEtat();
        setVisible(etat != EtatTache.PRET && (afficherFin || etat.estEnCours() || etat == EtatTache.ERREUR));
        boolean enCours = etat.estEnCours();
        barre.setVisible(enCours);
        annuler.setVisible(enCours);
        annuler.setEnabled(enCours);
        barre.setValeur(modele.getAvancement());
        boolean indetermine = enCours && modele.getAvancement() == 0;
        barre.setIndetermine(indetermine);
        Color couleur = etat == EtatTache.ERREUR ? Theme.ERREUR : etat == EtatTache.TERMINE ? Theme.SUCCES : Theme.ENCRE;
        message.setForeground(couleur);
        String texte = modele.getMessage() == null || modele.getMessage().isEmpty() ? " " : modele.getMessage();
        message.setText(Theme.html(texte, largeurTexte));
        if (enCours) {
            double restant = modele.getSecondesRestantes();
            String ecoule = Formats.duree(modele.getSecondesEcoulees()) + " \u00e9coul\u00e9es";
            String t = indetermine ? ecoule : Math.round(modele.getAvancement() * 100) + " % \u2014 " + ecoule
                    + (restant >= 0 ? ", encore environ " + Formats.duree(restant) : "");
            temps.setText(t);
        } else {
            temps.setText(" ");
        }
    }
}
