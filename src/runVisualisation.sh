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
# FONCTION : Lancement direct de la visualisation d'un tri (fenetre Swing)
#
# PARAMETRES : Ce programme prend en parametre
#              1: le generateur (mel, dec, alt, loc, ext ou nom historique)
#              2: la taille du tableau (100 a 500 conseille)
#              3: le pourcentage de desordre (0 a 100)
#              4: la repartition du desordre (debut, milieu, fin, zones, uniforme)
#              5: le nom de l'algorithme (ex : TimSort, TriParInsertion)
# (facultatif) 6: la graine du generateur pseudo-aleatoire
# (facultatif)    --capture image.png fraction : enregistre une image sans ouvrir de fenetre
# (facultatif)    --film dossier nombreImages  : enregistre une suite d'images
#

V_Vc_Class_Path="../build"
V_Vc_Json_Simple_Path="../lib/json-simple-1.1.1.jar"

case "$(uname -s)" in
  MINGW*|CYGWIN*|MSYS*) V_Vc_Separateur=";" ;;
  *) V_Vc_Separateur=":" ;;
esac

if [ "$#" -lt "5" ]; then
  echo "Usage : $0 generateur taille desordre repartition algorithme [graine] [--capture image.png fraction]" >&2
  echo "Exemple : $0 mel 200 30 uniforme TimSort 42" >&2
  exit 1
fi

if [ ! -d "${V_Vc_Class_Path}/Execution" ]; then
  ./compil.sh || exit 1
fi

java -cp "${V_Vc_Class_Path}${V_Vc_Separateur}${V_Vc_Json_Simple_Path}" ComparaisonTri.vue.FenetreVisualisation "$@"
exit $?
