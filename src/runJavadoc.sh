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
# FONCTION : Generation de la documentation Javadoc dans docs/api
#
# PARAMETRES : Ce programme ne prend aucun parametre
#              Il doit etre lance depuis le dossier src
#

V_Vc_Dossier_Doc="../docs/api"
V_Vc_Json_Simple_Path="../lib/json-simple-1.1.1.jar"
V_Vc_Junit_Path="../lib/junit-4.9.jar"

case "$(uname -s)" in
  MINGW*|CYGWIN*|MSYS*) V_Vc_Separateur=";" ;;
  *) V_Vc_Separateur=":" ;;
esac

rm -rf "${V_Vc_Dossier_Doc}"
mkdir -p "${V_Vc_Dossier_Doc}"
find ComparaisonTri Execution -name '*.java' > "${V_Vc_Dossier_Doc}/sources.txt"
javadoc -quiet -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -Xdoclint:none -author \
  -windowtitle "Analyse des algorithmes de tri" -doctitle "Analyse des algorithmes de tri" \
  -cp "${V_Vc_Json_Simple_Path}${V_Vc_Separateur}${V_Vc_Junit_Path}" -d "${V_Vc_Dossier_Doc}" @"${V_Vc_Dossier_Doc}/sources.txt"
V_N_Code_Retour=$?
rm -f "${V_Vc_Dossier_Doc}/sources.txt"
exit "${V_N_Code_Retour}"
