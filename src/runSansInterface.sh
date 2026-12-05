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
# FONCTION : Comparaison de tous les algorithmes de tri en ligne de commande,
#            puis visualisation d'un tri, histogramme ou dispersion des mesures
#
# PARAMETRES : Ce programme prend en parametre
#              1: le generateur (forme du desordre : mel, dec, alt, loc, ext,
#                 ou un nom historique comme desordreintervallemel)
#              2: la taille du tableau
#              3: le pourcentage de desordre (0 a 100)
#              4: la repartition du desordre (debut, milieu, fin, zones, uniforme)
# (facultatif) 5: la graine du generateur pseudo-aleatoire
# (facultatif) 6: le nombre de zones (repartition zones)
#

V_Vc_Class_Path="../build"
V_Vc_Json_Simple_Path="../lib/json-simple-1.1.1.jar"
V_Vc_Fichier_Moyennes="ComparaisonTri/modele/donnees/resultatsMoyensTris.json"
V_Vc_Fichier_Resultats="ComparaisonTri/modele/donnees/resultatsTris.json"

case "$(uname -s)" in
  MINGW*|CYGWIN*|MSYS*) V_Vc_Separateur=";" ;;
  *) V_Vc_Separateur=":" ;;
esac
V_Vc_Classpath="${V_Vc_Class_Path}${V_Vc_Separateur}${V_Vc_Json_Simple_Path}"

#
# Verifie qu'une valeur est un entier positif
#   1: la valeur a verifier
#   2: le nom du parametre (pour le message d'erreur)
#
verifier_entier() {
  local P_E_Vc_Valeur="${1}"
  local P_E_Vc_Nom="${2}"

  case "${P_E_Vc_Valeur}" in
    ''|*[!0-9]*)
      echo "Erreur : le parametre ${P_E_Vc_Nom} doit etre un entier positif (recu : ${P_E_Vc_Valeur})." >&2
      exit 1
      ;;
  esac
}

# Verification du nombre d'arguments
if [ "$#" -lt "4" ] || [ "$#" -gt "6" ]; then
  echo "Erreur : 4 a 6 arguments sont necessaires." >&2
  echo "Usage : $0 generateur taille desordre repartition [graine] [nombreZones]" >&2
  echo "Exemple : $0 mel 1000 30 uniforme 42" >&2
  exit 1
fi

V_Vc_Generateur="${1}"
V_Vc_Taille="${2}"
V_Vc_Desordre="${3}"
V_Vc_Repartition="${4}"
V_Vc_Graine="${5}"

verifier_entier "${V_Vc_Taille}" "taille"
verifier_entier "${V_Vc_Desordre}" "desordre"
if [ -n "${V_Vc_Graine}" ]; then
  verifier_entier "${V_Vc_Graine}" "graine"
else
  # Graine fixee ici pour que la visualisation utilise exactement les memes tableaux
  V_Vc_Graine="$(date +%s)"
fi
if [ "${V_Vc_Desordre}" -gt "100" ]; then
  echo "Erreur : le desordre est un pourcentage (0 a 100)." >&2
  exit 1
fi

if [ ! -d "${V_Vc_Class_Path}/Execution" ]; then
  ./compil.sh || exit 1
fi

# Affichage du menu pour choisir une option
printf "Choisissez une option (1, 2 ou 3) :\n1. Visualiser un tri\n2. Comparer les algorithmes (histogramme)\n3. Dispersion des mesures (ecart-type)\n"
read -r -p "Votre choix : " V_Vc_Option

# Execution de la comparaison de tous les algorithmes
java -cp "${V_Vc_Classpath}" Execution.SansInterface.ExecProgramme "${V_Vc_Generateur}" "${V_Vc_Taille}" \
  "${V_Vc_Desordre}" "${V_Vc_Repartition}" "${V_Vc_Graine}" ${6:+"${6}"}
V_N_Code_Retour=$?
if [ "${V_N_Code_Retour}" -ne "0" ]; then
  echo "Erreur lors de l'execution du programme Java." >&2
  exit 1
fi

case "${V_Vc_Option}" in
  1)
    # Liste a jour des algorithmes, fournie par le programme Java
    V_Vc_Algorithmes="$(java -cp "${V_Vc_Classpath}" Execution.Catalogue --noms 2> /dev/null | tr '\n' ' ')"
    while true; do
      printf "\nAlgorithmes disponibles :\n%s\n\n" "${V_Vc_Algorithmes}"
      read -r -p "Entrez le nom de l'algorithme a observer : " V_Vc_Nom_Algo

      # Comparaison sans tenir compte de la casse ni des espaces
      V_Vc_Nom_Saisi="$(echo "${V_Vc_Nom_Algo}" | tr -d '[:space:]' | tr '[:upper:]' '[:lower:]')"
      V_Vc_Liste_Minuscules="$(echo " ${V_Vc_Algorithmes} " | tr '[:upper:]' '[:lower:]')"
      case "${V_Vc_Liste_Minuscules}" in
        *" ${V_Vc_Nom_Saisi} "*)
          if [ -n "${V_Vc_Nom_Saisi}" ]; then
            break
          fi
          ;;
      esac
      echo "Nom d'algorithme invalide."
    done

    java -cp "${V_Vc_Classpath}" ComparaisonTri.vue.FenetreVisualisation "${V_Vc_Generateur}" "${V_Vc_Taille}" \
      "${V_Vc_Desordre}" "${V_Vc_Repartition}" "${V_Vc_Nom_Saisi}" "${V_Vc_Graine}"
    ;;
  2)
    python3 -m ComparaisonTri.vue.ComparaisonAlgorithmes "${V_Vc_Fichier_Moyennes}"
    ;;
  3)
    python3 -m ComparaisonTri.vue.EcartType "${V_Vc_Fichier_Resultats}"
    ;;
  *)
    echo "Option invalide. Veuillez choisir 1, 2 ou 3." >&2
    exit 1
    ;;
esac
exit 0
