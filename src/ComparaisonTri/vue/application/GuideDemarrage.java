package ComparaisonTri.vue.application;

/**
 * Texte du guide de demarrage affiche par le menu Aide.
 */
public final class GuideDemarrage {

    private GuideDemarrage() {
    }

    /** @return le guide, au format Markdown. */
    public static String texte() {
        return "# Guide de d\u00e9marrage\n\n"
                + "Ce logiciel r\u00e9pond \u00e0 la question du projet : **comment l'efficacit\u00e9 d'un algorithme de tri d\u00e9pend-elle "
                + "du d\u00e9sordre des donn\u00e9es ?** On mesure l'efficacit\u00e9 de trois fa\u00e7ons : le nombre de **comparaisons** "
                + "entre \u00e9l\u00e9ments, le nombre d'**acc\u00e8s aux donn\u00e9es** (lectures et \u00e9critures) et le **temps d'ex\u00e9cution**.\n\n"
                + "## Les \u00e9crans\n\n"
                + "| \u00c9cran | \u00c0 quoi il sert |\n|---|---|\n"
                + "| Accueil | Pr\u00e9sentation, documents du projet. |\n"
                + "| Comparer | Choisir un type de donn\u00e9es et classer les 20 algorithmes. |\n"
                + "| Voir un tri | Regarder un tri travailler, seul ou en duel contre un autre. |\n"
                + "| Exp\u00e9rimenter | Lancer une s\u00e9rie de mesures en faisant varier le d\u00e9sordre. |\n"
                + "| R\u00e9sultats | Courbes interactives et figures des exp\u00e9riences. |\n"
                + "| Algorithmes | Fiche de chaque algorithme : principe, complexit\u00e9, propri\u00e9t\u00e9s. |\n"
                + "| V\u00e9rifier | Tests automatiques du programme. |\n\n"
                + "## D\u00e9crire le d\u00e9sordre\n\n"
                + "- **Quantit\u00e9** : le pourcentage d'\u00e9l\u00e9ments qui ne sont pas \u00e0 leur place (0 % = tableau tri\u00e9).\n"
                + "- **R\u00e9partition** : o\u00f9 se trouvent ces \u00e9l\u00e9ments (partout, au d\u00e9but, au milieu, \u00e0 la fin, par zones).\n"
                + "- **Forme** : comment ils sont d\u00e9sordonn\u00e9s (m\u00e9lang\u00e9s, \u00e0 l'envers, en dents de scie, l\u00e9g\u00e8rement "
                + "d\u00e9plac\u00e9s, ou nouveaux \u00e9l\u00e9ments ins\u00e9r\u00e9s dans un tableau tri\u00e9).\n"
                + "- **Graine** : un num\u00e9ro de tirage. La m\u00eame graine redonne exactement le m\u00eame tableau, ce qui permet "
                + "de refaire une mesure.\n\n"
                + "Les **types de donn\u00e9es** propos\u00e9s (presque tri\u00e9, ajouts en fin, etc.) r\u00e8glent ces quatre param\u00e8tres "
                + "en un clic.\n\n"
                + "## Trois conseils\n\n"
                + "1. Commencez par **Voir un tri** avec une centaine d'\u00e9l\u00e9ments, puis essayez le mode duel : Tri par "
                + "insertion contre Tri fusion sur un tableau presque tri\u00e9, puis sur un tableau m\u00e9lang\u00e9.\n"
                + "2. Dans **Comparer**, changez seulement la quantit\u00e9 de d\u00e9sordre (1 %, 10 %, 100 %) et regardez le "
                + "classement changer.\n"
                + "3. Dans **Exp\u00e9rimenter**, l'exp\u00e9rience rapide dure moins d'une minute ; \u00ab Ma courbe \u00bb trace "
                + "l'efficacit\u00e9 de 0 \u00e0 100 % de d\u00e9sordre pour les donn\u00e9es de votre choix.\n\n"
                + "## Raccourcis\n\n"
                + "- Ctrl+1 \u00e0 Ctrl+7 : aller \u00e0 un \u00e9cran.\n"
                + "- Dans \u00ab Voir un tri \u00bb, apr\u00e8s un clic sur l'animation : barre d'espace (lecture/pause), fl\u00e8ches "
                + "gauche et droite (pas \u00e0 pas), D\u00e9but et Fin.\n\n"
                + "## O\u00f9 sont les fichiers ?\n\n"
                + "Vos exp\u00e9riences sont enregistr\u00e9es dans le dossier `resultats/mes_experiences` du projet, au format "
                + "CSV (lisible par un tableur). Les mesures et les figures du rapport sont dans `resultats`.\n";
    }
}
