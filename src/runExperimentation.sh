#!/bin/bash
#
# $Author$
#
# $RCSfile$
#
# $Date$
#
# $Revision$
#
# FONCTION : Campagne d'experimentations (mesure de tous les algorithmes sur un plan
#            d'experiences), puis affichage ou generation des figures d'analyse
#
# PARAMETRES : Ce programme prend en parametre (sinon, ils sont demandes)
# (facultatif) 1: l'action : e (executer la campagne), a (afficher), g (generer les figures)
# (facultatif) 2: le plan (action e) : complet, quantite, repartition, taille ou rapide
# (facultatif) 3: le nombre de graines par configuration (action e)
#

V_Vc_Class_Path="../build"
V_Vc_Json_Simple_Path="../lib/json-simple-1.1.1.jar"
V_Vc_Dossier_Resultats="../resultats"
V_Vc_Fichier_Campagne="${V_Vc_Dossier_Resultats}/campagne.csv"

case "$(uname -s)" in
  MINGW*|CYGWIN*|MSYS*) V_Vc_Separateur=";" ;;
  *) V_Vc_Separateur=":" ;;
esac

#
# Execute la campagne de mesures (programme Java)
#   1: le plan d'experiences
#   2: le nombre de graines par configuration
#
executer_experimentations() {
  local P_E_Vc_Plan="${1}"
  local P_E_N_Graines="${2}"

  if [ ! -d "${V_Vc_Class_Path}/Execution" ]; then
    ./compil.sh || exit 1
  fi

  echo "Campagne '${P_E_Vc_Plan}' avec ${P_E_N_Graines} graine(s) par configuration."
  echo "Resultats : ${V_Vc_Fichier_Campagne} (environ 5 minutes pour le plan complet)."
  java -Xms1g -Xmx1g -XX:+UseSerialGC -cp "${V_Vc_Class_Path}${V_Vc_Separateur}${V_Vc_Json_Simple_Path}" \
    Execution.Experimentation.ExecProgramme "${P_E_Vc_Plan}" "${V_Vc_Fichier_Campagne}" "${P_E_N_Graines}"
  return $?
}

#
# Genere toutes les figures et tables d'analyse (sans interface graphique)
#
generer_figures() {
  python3 -m ComparaisonTri.vue.AnalyseExperimentale "${V_Vc_Fichier_Campagne}" "${V_Vc_Dossier_Resultats}"
  return $?
}

#
# Ouvre l'explorateur interactif des resultats
#
afficher_experimentations() {
  python3 -m ComparaisonTri.vue.Experimentation "${V_Vc_Fichier_Campagne}"
  return $?
}

V_Vc_Choix="${1}"
if [ -z "${V_Vc_Choix}" ]; then
  read -r -p "Executer la campagne (e), afficher les resultats (a) ou generer les figures (g) ? " V_Vc_Choix
fi

case "${V_Vc_Choix}" in
  e)
    V_Vc_Plan="${2:-complet}"
    V_N_Graines="${3:-5}"
    case "${V_N_Graines}" in
      ''|*[!0-9]*)
        echo "Erreur : le nombre de graines doit etre un entier positif." >&2
        exit 1
        ;;
    esac
    executer_experimentations "${V_Vc_Plan}" "${V_N_Graines}"
    V_N_Code_Retour=$?
    if [ "${V_N_Code_Retour}" -eq "0" ]; then
      generer_figures
      V_N_Code_Retour=$?
    fi
    ;;
  a)
    afficher_experimentations
    V_N_Code_Retour=$?
    ;;
  g)
    generer_figures
    V_N_Code_Retour=$?
    ;;
  *)
    echo "Choix invalide : 'e' pour executer, 'a' pour afficher, 'g' pour generer les figures." >&2
    V_N_Code_Retour=1
    ;;
esac
exit "${V_N_Code_Retour}"
