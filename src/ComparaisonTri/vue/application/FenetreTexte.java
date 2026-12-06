package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.util.function.Consumer;

import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;

/**
 * Fenetre de lecture d'un texte (README, guide de demarrage) mis en forme.
 */
public final class FenetreTexte extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * @param parent   la fenetre principale.
     * @param titre    le titre de la fenetre.
     * @param markdown le texte au format Markdown.
     * @param liens    appele quand l'utilisateur clique sur un lien.
     */
    public FenetreTexte(Window parent, String titre, String markdown, final Consumer<String> liens) {
        super(parent, titre, ModalityType.MODELESS);
        JEditorPane texte = new JEditorPane();
        HTMLEditorKit kit = new HTMLEditorKit();
        StyleSheet style = kit.getStyleSheet();
        style.addRule("body { font-family: SansSerif; font-size: 13pt; color: #191919; margin: 14px 22px; }");
        style.addRule("h1 { font-size: 20pt; margin-top: 6px; } h2 { font-size: 16pt; margin-top: 16px; }");
        style.addRule("h3 { font-size: 14pt; margin-top: 12px; }");
        style.addRule("pre { font-family: Monospaced; font-size: 11pt; background: #F4F5F7; padding: 8px; }");
        style.addRule("code { font-family: Monospaced; font-size: 11pt; background: #F4F5F7; }");
        style.addRule("th { background: #EEF1F4; text-align: left; } td, th { border: 1px solid #DFE3E8; }");
        style.addRule("a { color: #1A62B5; }");
        texte.setEditorKit(kit);
        texte.setEditable(false);
        texte.setText(Markdown.versHtml(markdown));
        texte.setCaretPosition(0);
        texte.addHyperlinkListener(e -> {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED && liens != null) {
                liens.accept(e.getDescription());
            }
        });
        JPanel contenu = new JPanel(new BorderLayout());
        contenu.add(Theme.defilement(texte), BorderLayout.CENTER);
        JPanel bas = Theme.transparent(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        Bouton fermer = new Bouton("Fermer", Bouton.Style.SECONDAIRE);
        fermer.addActionListener(e -> dispose());
        bas.add(fermer);
        contenu.add(bas, BorderLayout.SOUTH);
        setContentPane(contenu);
        setSize(new Dimension(920, 720));
        setLocationRelativeTo(parent);
    }
}
