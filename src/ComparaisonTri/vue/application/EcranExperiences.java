package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;

import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.ModeleExperience;
import ComparaisonTri.modele.application.ParametresTableau;
import ComparaisonTri.modele.application.PlanExperience;

/**
 * Ecran "Experimenter" : lancement d'une campagne de mesures (plans du rapport ou courbe
 * personnalisee), avec suivi de l'avancement.
 */
public final class EcranExperiences extends Ecran {

    private static final long serialVersionUID = 1L;

    /** Actions de l'utilisateur, traitees par le controleur. */
    public interface Actions {
        /** Lancer l'experience choisie. */
        void lancer();

        /** Arreter l'experience en cours. */
        void annuler();

        /** Ouvrir les resultats de la derniere experience. */
        void voirResultats();

        /** Ouvrir le dossier des experiences. */
        void ouvrirDossier();
    }

    private final ModeleExperience modele;
    private final Map<PlanExperience, JRadioButton> choix = new EnumMap<>(PlanExperience.class);
    private final PanneauParametres parametres = new PanneauParametres(5000, ParametresTableau.TAILLE_MAX, false);
    private final JPanel zonePersonnalisee = Theme.transparent(new BorderLayout());
    private final JSpinner graines = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
    private final JLabel estimation = Theme.texte(" ");
    private final Bouton lancer = new Bouton("Lancer l'exp\u00e9rience", Icones.icone(Icones.Nom.EXPERIMENTER, 18,
            Color.WHITE), Bouton.Style.PRINCIPAL);
    private final BarreProgression progression = new BarreProgression(470);
    private final JPanel fin = Theme.transparent(new BorderLayout(0, 10));
    private final JLabel texteFin = Theme.texte(" ");
    private final Bouton voirResultats = new Bouton("Voir les courbes", Icones.icone(Icones.Nom.RESULTATS, 18,
            Color.WHITE), Bouton.Style.PRINCIPAL);
    private final JTextArea journal = new JTextArea(8, 40);
    private Actions actions;

    /** @param modele le modele observe. */
    public EcranExperiences(ModeleExperience modele) {
        super("Exp\u00e9rimenter",
                "Mesurez les 20 algorithmes sur de nombreux tableaux pour voir comment leur efficacit\u00e9 d\u00e9pend du d\u00e9sordre.");
        this.modele = modele;

        JPanel contenu = Theme.transparent(new BorderLayout(18, 0));
        contenu.add(colonneGauche(), BorderLayout.WEST);
        contenu.add(colonneDroite(), BorderLayout.CENTER);
        setContenu(contenu);

        modele.ajouterEcouteur(e -> {
            if ("etat".equals(e.getPropertyName()) || "fichier".equals(e.getPropertyName())) {
                actualiserEtat();
            } else if ("journal".equals(e.getPropertyName())) {
                journal.append(e.getNewValue() + "\n");
                journal.setCaretPosition(journal.getDocument().getLength());
            }
        });
        progression.lier(modele);
        choix.get(PlanExperience.RAPIDE).setSelected(true);
        actualiserPlan();
        actualiserEtat();
    }

    private JComponent colonneGauche() {
        JPanel carte = Theme.carte(null);
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.add(Theme.sousTitre("1. L'exp\u00e9rience"));
        carte.add(Box.createVerticalStrut(6));
        ButtonGroup groupe = new ButtonGroup();
        for (PlanExperience p : PlanExperience.values()) {
            JRadioButton r = new JRadioButton("<html><b>" + p.getTitre() + "</b></html>");
            r.setOpaque(false);
            r.setAlignmentX(LEFT_ALIGNMENT);
            r.addActionListener(e -> actualiserPlan());
            groupe.add(r);
            choix.put(p, r);
            carte.add(Box.createVerticalStrut(6));
            carte.add(r);
            JLabel d = Theme.paragraphe(p.getDescription(), 290, Theme.ENCRE_SECONDAIRE);
            d.setBorder(Theme.marges(0, 26, 0, 0));
            carte.add(d);
            if (p.estPersonnalise()) {
                zonePersonnalisee.setBorder(Theme.marges(8, 26, 4, 0));
                zonePersonnalisee.add(parametres, BorderLayout.CENTER);
                zonePersonnalisee.setAlignmentX(LEFT_ALIGNMENT);
                carte.add(zonePersonnalisee);
            }
        }
        parametres.surModification(this::actualiserEstimation);

        carte.add(Box.createVerticalStrut(16));
        carte.add(Theme.sousTitre("2. La pr\u00e9cision"));
        carte.add(Box.createVerticalStrut(8));
        JPanel ligne = Theme.transparent(new BorderLayout(8, 0));
        JLabel l = Theme.texte("Tableaux par configuration");
        l.setLabelFor(graines);
        ligne.add(l, BorderLayout.CENTER);
        ligne.add(graines, BorderLayout.EAST);
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        carte.add(ligne);
        carte.add(Theme.paragraphe("Chaque configuration est mesur\u00e9e sur plusieurs tableaux tir\u00e9s au hasard ; on garde la "
                + "moyenne (la m\u00e9diane pour le temps). Plus il y en a, plus les courbes sont fiables\u2026 et plus c'est long.",
                300, Theme.ENCRE_SECONDAIRE));
        graines.addChangeListener(e -> actualiserEstimation());
        carte.add(Box.createVerticalStrut(12));
        carte.add(estimation);
        carte.add(Box.createVerticalStrut(12));
        lancer.setAlignmentX(LEFT_ALIGNMENT);
        lancer.addActionListener(e -> actions.lancer());
        carte.add(lancer);

        JPanel colonne = Theme.transparent(new BorderLayout());
        colonne.add(carte, BorderLayout.NORTH);
        javax.swing.JScrollPane s = defilement(colonne);
        s.setPreferredSize(new Dimension(370, 100));
        return s;
    }

    private JComponent colonneDroite() {
        JPanel carte = Theme.carte(null);
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.add(Theme.sousTitre("Ce que l'on mesure"));
        carte.add(Box.createVerticalStrut(6));
        carte.add(Theme.paragraphe("Pour chaque configuration (taille, quantit\u00e9, r\u00e9partition et forme du d\u00e9sordre), le "
                + "programme fabrique des tableaux puis les fait trier par les 20 algorithmes. Il compte les **comparaisons**"
                + " entre \u00e9l\u00e9ments, les **acc\u00e8s aux donn\u00e9es** (lectures et \u00e9critures, m\u00e9moire auxiliaire comprise) et "
                + "chronom\u00e8tre le **temps d'ex\u00e9cution**. Les mesures sont enregistr\u00e9es dans un fichier, que l'\u00e9cran "
                + "R\u00e9sultats transforme en courbes.", 520, Theme.ENCRE));
        carte.add(Box.createVerticalStrut(8));
        carte.add(Theme.paragraphe("Vous pouvez continuer \u00e0 utiliser les autres \u00e9crans pendant l'exp\u00e9rience. \u00c9vitez "
                + "seulement les programmes lourds en parall\u00e8le : ils fausseraient les temps mesur\u00e9s.", 520,
                Theme.ENCRE_SECONDAIRE));
        carte.add(Box.createVerticalStrut(16));
        progression.setAlignmentX(LEFT_ALIGNMENT);
        progression.surAnnulation(e -> actions.annuler());
        carte.add(progression);

        fin.setAlignmentX(LEFT_ALIGNMENT);
        fin.add(texteFin, BorderLayout.NORTH);
        JPanel boutons = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        voirResultats.addActionListener(e -> actions.voirResultats());
        Bouton dossier = new Bouton("Ouvrir le dossier", Icones.icone(Icones.Nom.DOSSIER, 16, Theme.ENCRE),
                Bouton.Style.SECONDAIRE);
        dossier.addActionListener(e -> actions.ouvrirDossier());
        boutons.add(voirResultats);
        boutons.add(Box.createHorizontalStrut(10));
        boutons.add(dossier);
        fin.add(boutons, BorderLayout.CENTER);
        fin.setBorder(Theme.marges(12, 0, 0, 0));
        carte.add(fin);

        carte.add(Box.createVerticalStrut(16));
        JLabel titreJournal = Theme.legende("Journal");
        carte.add(titreJournal);
        carte.add(Box.createVerticalStrut(4));
        journal.setEditable(false);
        journal.setLineWrap(true);
        journal.setWrapStyleWord(true);
        journal.setFont(Theme.police(java.awt.Font.PLAIN, 12));
        javax.swing.JScrollPane s = Theme.defilementBorde(journal);
        s.setAlignmentX(LEFT_ALIGNMENT);
        s.setPreferredSize(new Dimension(500, 160));
        carte.add(s);

        JPanel colonne = Theme.transparent(new BorderLayout());
        colonne.add(carte, BorderLayout.NORTH);
        return colonne;
    }

    /** @param a les actions de l'utilisateur (le controleur). */
    public void setActions(Actions a) {
        this.actions = a;
    }

    /** @return le formulaire du plan personnalise. */
    public PanneauParametres getPanneauParametres() {
        return parametres;
    }

    /** @return le plan choisi. */
    public PlanExperience getPlan() {
        for (Map.Entry<PlanExperience, JRadioButton> e : choix.entrySet()) {
            if (e.getValue().isSelected()) {
                return e.getKey();
            }
        }
        return PlanExperience.RAPIDE;
    }

    /** @return le nombre de tableaux par configuration. */
    public int getGraines() {
        return (Integer) graines.getValue();
    }

    private void actualiserPlan() {
        zonePersonnalisee.setVisible(getPlan().estPersonnalise());
        actualiserEstimation();
        revalidate();
    }

    private void actualiserEstimation() {
        PlanExperience p = getPlan();
        int taille = 5000;
        if (p.estPersonnalise()) {
            try {
                taille = parametres.lire().getTaille();
            } catch (IllegalArgumentException e) {
                taille = 5000;
            }
        }
        double s = p.dureeEstimee(getGraines(), taille);
        estimation.setText(Theme.html("Dur\u00e9e estim\u00e9e : **" + Formats.dureeApprox(s) + "**", 300));
        estimation.setIcon(Icones.icone(Icones.Nom.AIDE, 16, Theme.ENCRE_SECONDAIRE));
        estimation.setToolTipText("Estimation pour un ordinateur \u00e0 deux c\u0153urs ; souvent moins sur une machine r\u00e9cente.");
    }

    private void actualiserEtat() {
        boolean enCours = modele.getEtat().estEnCours();
        lancer.setEnabled(!enCours);
        lancer.setText(enCours ? "Exp\u00e9rience en cours\u2026" : "Lancer l'exp\u00e9rience");
        for (JRadioButton r : choix.values()) {
            r.setEnabled(!enCours);
        }
        parametres.setActif(!enCours);
        graines.setEnabled(!enCours);
        File f = modele.getFichier();
        boolean termine = modele.getEtat() == EtatTache.TERMINE && f != null;
        boolean partiel = modele.getEtat() == EtatTache.ANNULE && f != null && f.length() > 0;
        fin.setVisible(termine || partiel);
        if (termine || partiel) {
            texteFin.setText(Theme.html((termine ? "Les mesures sont enregistr\u00e9es dans le fichier **"
                    : "Les mesures d\u00e9j\u00e0 faites sont enregistr\u00e9es dans **") + f.getName() + "**.", 520));
        }
        revalidate();
    }
}
