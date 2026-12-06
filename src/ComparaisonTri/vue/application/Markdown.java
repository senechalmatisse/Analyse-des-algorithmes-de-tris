package ComparaisonTri.vue.application;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Conversion simple de Markdown en HTML (titres, listes, tableaux, code, gras, liens), suffisante
 * pour afficher le README et le guide dans l'application.
 */
public final class Markdown {

    private static final Pattern TITRE = Pattern.compile("^(#{1,6})\\s+(.*)$");
    private static final Pattern NUMERO = Pattern.compile("^\\s*\\d+[.)]\\s+(.*)$");
    private static final Pattern PUCE = Pattern.compile("^\\s*[-*+]\\s+(.*)$");

    private Markdown() {
    }

    /**
     * @param texte le texte Markdown.
     * @return le document HTML.
     */
    public static String versHtml(String texte) {
        StringBuilder h = new StringBuilder("<html><body>");
        String[] lignes = texte.replace("\r", "").split("\n");
        boolean code = false;
        String liste = null;
        boolean tableau = false;
        boolean paragraphe = false;
        for (int i = 0; i < lignes.length; i++) {
            String l = lignes[i];
            if (l.trim().startsWith("```")) {
                fermer(h, liste, tableau, paragraphe);
                liste = null;
                tableau = false;
                paragraphe = false;
                h.append(code ? "</pre>" : "<pre>");
                code = !code;
                continue;
            }
            if (code) {
                h.append(echapper(l)).append('\n');
                continue;
            }
            String t = l.trim();
            Matcher m;
            if (t.startsWith("|")) {
                if (!tableau) {
                    fermer(h, liste, false, paragraphe);
                    liste = null;
                    paragraphe = false;
                    h.append("<table cellspacing='0' cellpadding='4'>");
                    tableau = true;
                }
                if (t.matches("\\|?[\\s:|-]+\\|?")) {
                    continue;
                }
                boolean entete = i + 1 < lignes.length && lignes[i + 1].trim().matches("\\|?[\\s:|-]+\\|?")
                        && lignes[i + 1].contains("-");
                h.append("<tr>");
                String[] cellules = t.replaceAll("^\\|", "").replaceAll("\\|$", "").split("\\|");
                for (String c : cellules) {
                    h.append(entete ? "<th>" : "<td>").append(enLigne(c.trim())).append(entete ? "</th>" : "</td>");
                }
                h.append("</tr>");
                continue;
            }
            if (tableau) {
                h.append("</table>");
                tableau = false;
            }
            if (t.startsWith(">")) {
                fermer(h, liste, false, paragraphe);
                liste = null;
                paragraphe = false;
                h.append("<blockquote><i>").append(enLigne(t.replaceFirst("^>\\s?", ""))).append("</i></blockquote>");
            } else if ((m = TITRE.matcher(t)).matches()) {
                fermer(h, liste, false, paragraphe);
                liste = null;
                paragraphe = false;
                int n = m.group(1).length();
                h.append("<h").append(n).append('>').append(enLigne(m.group(2))).append("</h").append(n).append('>');
            } else if ((m = PUCE.matcher(l)).matches() || (m = NUMERO.matcher(l)).matches()) {
                String type = PUCE.matcher(l).matches() ? "ul" : "ol";
                if (paragraphe) {
                    h.append("</p>");
                    paragraphe = false;
                }
                if (!type.equals(liste)) {
                    if (liste != null) {
                        h.append("</").append(liste).append('>');
                    }
                    h.append('<').append(type).append('>');
                    liste = type;
                }
                h.append("<li>").append(enLigne(m.group(1))).append("</li>");
            } else if (t.isEmpty()) {
                fermer(h, liste, false, paragraphe);
                liste = null;
                paragraphe = false;
            } else if (t.matches("-{3,}|\\*{3,}")) {
                fermer(h, liste, false, paragraphe);
                liste = null;
                paragraphe = false;
                h.append("<hr>");
            } else {
                if (liste != null) {
                    h.append(' ').append(enLigne(t));
                    continue;
                }
                if (!paragraphe) {
                    h.append("<p>");
                    paragraphe = true;
                } else {
                    h.append(' ');
                }
                h.append(enLigne(t));
            }
        }
        if (code) {
            h.append("</pre>");
        }
        fermer(h, liste, tableau, paragraphe);
        return h.append("</body></html>").toString();
    }

    private static void fermer(StringBuilder h, String liste, boolean tableau, boolean paragraphe) {
        if (paragraphe) {
            h.append("</p>");
        }
        if (liste != null) {
            h.append("</").append(liste).append('>');
        }
        if (tableau) {
            h.append("</table>");
        }
    }

    private static String echapper(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String enLigne(String s) {
        String t = echapper(s);
        t = t.replaceAll("!\\[([^\\]]*)\\]\\(([^)]*)\\)", "[image : $1]");
        t = t.replaceAll("\\[([^\\]]+)\\]\\(([^)\\s]+)\\)", "<a href='$2'>$1</a>");
        t = t.replaceAll("`([^`]+)`", "<code>$1</code>");
        t = t.replaceAll("\\*\\*([^*]+)\\*\\*", "<b>$1</b>");
        t = t.replaceAll("(^|[\\s(])\\*([^*\\s][^*]*)\\*", "$1<i>$2</i>");
        return t;
    }
}
