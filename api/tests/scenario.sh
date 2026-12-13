#!/usr/bin/env bash

B=http://localhost:3000

echo "=== Scénario de test de l'API ==="

read -p "E-mail étudiant : " EMAIL_E
read -s -p "Mot de passe étudiant : " MDP_E
echo

E=$(curl -s -X POST "$B/api/auth/connexion" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$EMAIL_E\",\"motDePasse\":\"$MDP_E\"}" \
  | node -pe "JSON.parse(require('fs').readFileSync(0)).jeton")

if [ -z "$E" ] || [ "$E" = "undefined" ]; then
  echo "Erreur : connexion étudiant échouée."
  exit 1
fi

test_api() {
  ATTENDU="$1"
  DESCRIPTION="$2"
  shift 2

  OBTENU=$(curl -s -o /dev/null -w "%{http_code}" "$@")

  echo "$DESCRIPTION : attendu=$ATTENDU, obtenu=$OBTENU"
}

echo "=== Tests étudiant ==="

test_api 200 "GET /api/moi" \
  "$B/api/moi" -H "Authorization: Bearer $E"

test_api 200 "GET /api/matieres" \
  "$B/api/matieres" -H "Authorization: Bearer $E"

test_api 200 "GET /api/notes" \
  "$B/api/notes" -H "Authorization: Bearer $E"

test_api 200 "GET /api/notes/1" \
  "$B/api/notes/1" -H "Authorization: Bearer $E"

test_api 200 "GET /api/etudiants/3/moyenne" \
  "$B/api/etudiants/3/moyenne" -H "Authorization: Bearer $E"

echo "=== Tests de sécurité ==="

test_api 200 "Filtre étudiant 4" \
  "$B/api/notes?etudiant=4" -H "Authorization: Bearer $E"

test_api 404 "Note d'un autre étudiant" \
  "$B/api/notes/10" -H "Authorization: Bearer $E"

test_api 403 "POST interdit à l'étudiant" \
  -X POST "$B/api/notes" \
  -H "Authorization: Bearer $E" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":20}'

test_api 401 "Requête sans jeton" \
  "$B/api/notes"

test_api 401 "Jeton tronqué" \
  "$B/api/notes" \
  -H "Authorization: Bearer ${E:0:20}"

echo "=== Test du jeton falsifié ==="

CHARGE=$(node -e "console.log(Buffer.from(process.argv[1],'base64url').toString())" \
  "$(echo "$E" | cut -d. -f2)")

FAUX=$(echo "$CHARGE" | sed 's/"etudiant"/"enseignant"/')

P=$(node -e "console.log(Buffer.from(process.argv[1]).toString('base64url'))" \
  "$FAUX")

H=$(echo "$E" | cut -d. -f1)
S=$(echo "$E" | cut -d. -f3)

test_api 401 "Jeton falsifié" \
  "$B/api/etudiants" \
  -H "Authorization: Bearer $H.$P.$S"

echo "=== Connexion enseignant ==="

read -p "E-mail enseignant : " EMAIL_T
read -s -p "Mot de passe enseignant : " MDP_T
echo

T=$(curl -s -X POST "$B/api/auth/connexion" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$EMAIL_T\",\"motDePasse\":\"$MDP_T\"}" \
  | node -pe "JSON.parse(require('fs').readFileSync(0)).jeton")

if [ -z "$T" ] || [ "$T" = "undefined" ]; then
  echo "Erreur : connexion enseignant échouée."
  exit 1
fi

echo "=== Tests enseignant ==="

test_api 200 "GET /api/etudiants" \
  "$B/api/etudiants" \
  -H "Authorization: Bearer $T"

test_api 400 "Note de 25" \
  -X POST "$B/api/notes" \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":25}'

test_api 400 "Note quinze" \
  -X POST "$B/api/notes" \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":"quinze"}'

test_api 400 "JSON mal formé" \
  -X POST "$B/api/notes" \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":15'

echo "=== Création, modification et suppression ==="

TMP=$(mktemp)
trap 'rm -f "$TMP"' EXIT

CODE=$(curl -s -o "$TMP" -w "%{http_code}" \
  -X POST "$B/api/notes" \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":15,"commentaire":"Bien"}')

echo "POST création : attendu=201, obtenu=$CODE"

if [ "$CODE" = "201" ]; then
  NOTE_ID=$(node -pe \
    "JSON.parse(require('fs').readFileSync(0,'utf8')).id" < "$TMP")

  test_api 200 "PATCH modification" \
    -X PATCH "$B/api/notes/$NOTE_ID" \
    -H "Authorization: Bearer $T" \
    -H "Content-Type: application/json" \
    -d '{"valeur":12}'

  test_api 204 "Premier DELETE" \
    -X DELETE "$B/api/notes/$NOTE_ID" \
    -H "Authorization: Bearer $T"

  test_api 404 "Deuxième DELETE" \
    -X DELETE "$B/api/notes/$NOTE_ID" \
    -H "Authorization: Bearer $T"
fi

echo "=== Test de deux POST identiques ==="

for i in 1 2; do
  CODE=$(curl -s -o "$TMP" -w "%{http_code}" \
    -X POST "$B/api/notes" \
    -H "Authorization: Bearer $T" \
    -H "Content-Type: application/json" \
    -d '{"etudiantId":3,"matiereId":1,"valeur":14,"commentaire":"Test doublon"}')

  echo "POST $i : attendu=201, obtenu=$CODE"

  if [ "$CODE" = "201" ]; then
    node -pe \
      "'Note créée : ' + JSON.parse(require('fs').readFileSync(0,'utf8')).id" < "$TMP"
  fi
done

echo "=== Fin du scénario de test ==="



# TP 6 — Tests de notre API Java
B2=http://localhost:8080
erreurs_tp6=0

tp6_test() {
    label="$1"
    attendu="$2"
    shift 2

    obtenu=$(curl -s -o /dev/null -w "%{http_code}" "$@")
    echo "$label : attendu=$attendu ; obtenu=$obtenu"

    if [ "$obtenu" != "$attendu" ]; then
        erreurs_tp6=$((erreurs_tp6 + 1))
    fi
}

tp6_test "GET matieres" 200 "$B2/api/matieres"
tp6_test "GET notes etudiant 3" 200 "$B2/api/notes?etudiant=3"
tp6_test "GET notes abc" 400 "$B2/api/notes?etudiant=abc"

tp6_test "Injection OR" 400 --get "$B2/api/notes" \
    --data-urlencode "etudiant=3 OR 1=1"

tp6_test "Injection UNION" 400 --get "$B2/api/notes" \
    --data-urlencode "etudiant=0 UNION SELECT 1,2,3,4,CURRENT_USER"

tp6_test "GET releve" 200 "$B2/releve?etudiant=3"
tp6_test "GET JSP protegee" 404 "$B2/WEB-INF/releve.jsp"

tp6_test "POST note 25" 400 -d \
    "etudiant=3&matiereId=1&valeur=25" "$B2/releve"

tp6_test "POST note correcte" 302 -d \
    "etudiant=3&matiereId=1&valeur=16&commentaire=Test" "$B2/releve"

echo "Erreurs TP 6 : $erreurs_tp6"



