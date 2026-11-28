Journal de tests — Séance 2

Étape 0 — Des serveurs faits pour les tests

Test 1 — httpbin.org/anything

Commande :

curl -s https://httpbin.org/anything -H "X-Binome: 7" -d '{"valeur": 15}'

Code HTTP : {
  "args": {},
  "headers": {
    "Accept": "*/*",
    "Content-Length": "14",
    "Content-Type": "application/x-www-form-urlencoded",
    "Host": "httpbin.org",
    "User-Agent": "curl/8.21.0",
    "X-Binome": "7"
  },
  "method": "POST",
  "origin": "102.214.208.119",
  "url": "https://httpbin.org/anything",
  "data": "",
  "files": {},
  "form": {
    "{\"valeur\": 15}": ""
  },
  "json": null
}

Conclusion : curl choisit automatiquement la méthode POST grâce à l’option -d. L’en-tête X-Binome: 7 est transmis. Le Content-Type est application/x-www-form-urlencoded et les données apparaissent dans form. Pour envoyer du JSON, il faut ajouter Content-Type: application/json.

Test 2 — HTTP 418

Commande :

curl -i https://httpbin.org/status/418

Code HTTP : 418
HTTP/2 418 
access-control-allow-credentials: true
access-control-allow-origin: *
access-control-expose-headers: Retry-After, RateLimit, RateLimit-Policy, WWW-Authenticate
content-length: 135
x-content-type-options: nosniff
x-more-info: http://tools.ietf.org/html/rfc2324
date: Sat, 28 Nov 2026 13:48:22 GMT


    -=[ teapot ]=-

       _...._
     .'  _ _ `.
    | ."` ^ `". _,
    \_;`"---"`|//
      |       ;/
      \_     _/
        `"""`

Conclusion : Le code 418 correspond à « I’m a teapot ». En HTTP/2, le texte peut ne pas apparaître dans la ligne de statut.

Test 3 — Certificat HTTPS expiré

Commande :

curl https://expired.badssl.com ; echo "code de sortie : $?"

Code de sortie : curl: (60) SSL certificate OpenSSL verify result: certificate has expired (10)
More details here: https://curl.se/docs/sslcerts.html

curl failed to verify the legitimacy of the server and therefore could not
establish a secure connection to it. To learn more about this situation and
how to fix it, please visit the webpage mentioned above.
code de sortie : 60

Conclusion:  Le certificat TLS du site est expiré. Par conséquent, curl refuse la connexion HTTPS et renvoie le code de sortie 60, qui indique un échec de vérification du certificat.


Étape 1 — Se connecter

Test 1 — Connexion avec les identifiants corrects

Commande :

B=http://localhost:3000
curl -i -X POST $B/api/auth/connexion \
  -H "Content-Type: application/json" \
  -d '{"email":"etudiant1@fst.mr","motDePasse":"Etu2026!"}'

Code HTTP : HTTP/1.1 200 OK
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 251
ETag: W/"fb-0PLw8Krp9bK87fva9SdMdBkGNa4"
Date: Sat, 28 Nov 2026 14:16:31 GMT
Connection: keep-alive
Keep-Alive: timeout=5

{"jeton":"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOjMsInJvbGUiOiJldHVkaWFudCIsImV4cCI6MTc5NTg3ODk5MX0.4zBT8LBZw5WqVTeUkOcgJQAB3B9fOLR73hC4FnmltTg","utilisateur":{"id":3,"nom":"Aminetou (étudiant 1)","email":"etudiant1@fst.mr","role":"etudiant"}}.


Conclusion : La connexion avec les identifiants corrects permet d’authentifier l’étudiant et de récupérer un jeton d’accès.

Test 2 — Connexion avec un mot de passe incorrect

Commande :

curl -i -X POST $B/api/auth/connexion \
  -H "Content-Type: application/json" \
  -d '{"email":"etudiant1@fst.mr","motDePasse":"Etu1111"}'

Code HTTP : 

HTTP/1.1 401 Unauthorized
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 74
ETag: W/"4a-FmGBCCfVowx9Aj1sPptJ1O/D2sw"
Date: Sat, 28 Nov 2026 14:13:45 GMT
Connection: keep-alive
Keep-Alive: timeout=5

{"erreur":"non_authentifie","message":"E-mail ou mot de passe incorrect."}

Conclusion : L’API refuse la connexion lorsque le mot de passe est incorrect et renvoie une erreur d’authentification.

Test 3 — Connexion avec un e-mail inexistant

Commande :

curl -i -X POST $B/api/auth/connexion \
  -H "Content-Type: application/json" \
  -d '{"email":"inexistant@mesnotes.test","motDePasse":"Etu2026!"}'

Code HTTP :

 HTTP/1.1 401 Unauthorized
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 74
ETag: W/"4a-FmGBCCfVowx9Aj1sPptJ1O/D2sw"
Date: Sat, 28 Nov 2026 14:13:45 GMT
Connection: keep-alive
Keep-Alive: timeout=5

{"erreur":"non_authentifie","message":"E-mail ou mot de passe incorrect."}

Conclusion : L’API refuse également la connexion avec un e-mail inexistant. Les deux erreurs doivent présenter le même message afin d’éviter de révéler si un compte existe.

Test 4 — Récupération du jeton

Commande :

E=$(curl -s -X POST $B/api/auth/connexion \
  -H "Content-Type: application/json" \
  -d '{"email":"etudiant1@fst.mr","motDePasse":"Etu2026!"}' \
  | node -pe "JSON.parse(require('fs').readFileSync(0)).jeton")
echo $E

Code HTTP : eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOjMsInJvbGUiOiJldHVkaWFudCIsImV4cCI6MTc5NTg3OTU2NH0.pMhESNPjx8YjSrC7HfeSurJHwgLDFsoP1SHjN4U-f94

Conclusion : Le jeton d’authentification de l’étudiant a été récupéré et enregistré dans la variable E pour les requêtes suivantes.


Étape 2 — Parcourir l’API en étudiant

Test 1 — GET /api/moi

Commande :
curl -i $B/api/moi -H "Authorization: Bearer $E"

Code HTTP : 

HTTP/1.1 200 OK
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 84
ETag: W/"54-v68fihQORCL5pFkdZ4c7pP5T6Bo"
Date: Sat, 28 Nov 2026 15:25:03 GMT
Connection: keep-alive
Keep-Alive: timeout=5

{"id":3,"nom":"Aminetou (étudiant 1)","email":"etudiant1@fst.mr","role":"etudiant"}


Conclusion :
L’API authentifie l’étudiant grâce à son jeton et renvoie ses informations : identifiant 3, nom Aminetou, adresse e-mail et rôle étudiant.

Test 2 — GET /api/matieres

Commande :
curl -i $B/api/matieres -H "Authorization: Bearer $E"

Code HTTP :  (après renouvellement du jeton)

HTTP/1.1 200 OK
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 380
ETag: W/"17c-0YE88ehluau/lQbFQX03EGP1+x4"
Date: Sat, 28 Nov 2026 15:33:12 GMT
Connection: keep-alive
Keep-Alive: timeout=5

[{"id":1,"code":"WEB","intitule":"Développement web et mobile","coefficient":3},{"id":2,"code":"CRYPTO","intitule":"Cryptographie appliquée","coefficient":3},{"id":3,"code":"RES","intitule":"Sécurité des réseaux","coefficient":2},{"id":4,"code":"SYS","intitule":"Sécurité des systèmes","coefficient":2},{"id":5,"code":"ANG","intitule":"Anglais technique","coefficient":1}]

Conclusion :
L’API autorise l’étudiant authentifié à consulter la liste des matières. Une première tentative a renvoyé 401 avec le message « Jeton absent, invalide ou expiré ». Après renouvellement du jeton, la requête a réussi.

Test 3 — GET /api/notes

Commande :
curl -i $B/api/notes -H "Authorization: Bearer $E"

Code HTTP : 

HTTP/1.1 200 OK
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 427
ETag: W/"1ab-nIm0TXJVoYf6ovTzeRrszkZa/BY"
Date: Sat, 28 Nov 2026 15:35:14 GMT
Connection: keep-alive
Keep-Alive: timeout=5

[{"id":1,"etudiantId":3,"matiereId":1,"valeur":13,"commentaire":"","publieeLe":"2026-10-30T09:00:00.000Z"},{"id":2,"etudiantId":3,"matiereId":2,"valeur":11,"commentaire":"","publieeLe":"2026-10-08T09:00:00.000Z"},{"id":3,"etudiantId":3,"matiereId":4,"valeur":13,"commentaire":"","publieeLe":"2026-10-11T09:00:00.000Z"},{"id":4,"etudiantId":3,"matiereId":5,"valeur":16.5,"commentaire":"","publieeLe":"2026-11-06T09:00:00.000Z"}]


Conclusion :
L’API permet à l’étudiant authentifié de consulter ses notes.

Test 4 — GET /api/notes/{id}

Commande :
curl -i $B/api/notes/1 -H "Authorization: Bearer $E"

Code HTTP : 

HTTP/1.1 200 OK
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 105
ETag: W/"69-SpvTTU6fSGIHTomtnffDxqakerI"
Date: Sat, 28 Nov 2026 15:38:23 GMT
Connection: keep-alive
Keep-Alive: timeout=5

{"id":1,"etudiantId":3,"matiereId":1,"valeur":13,"commentaire":"","publieeLe":"2026-10-30T09:00:00.000Z"}

Conclusion :
L’API permet de consulter une note individuelle appartenant à l’étudiant authentifié.

Test 5 — GET /api/etudiants/3/moyenne

Commande :
curl -i $B/api/etudiants/3/moyenne -H "Authorization: Bearer $E"

Code HTTP : 

HTTP/1.1 200 OK
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 30
ETag: W/"1e-GL8LfoEShB3/E4Dq264FdfBBnHM"
Date: Sat, 28 Nov 2026 15:41:08 GMT
Connection: keep-alive
Keep-Alive: timeout=5

{"moyenne":12.72,"admis":true}

Conclusion :
L’API autorise l’étudiant à consulter sa moyenne à partir de son identifiant .


Étape 3 — Essayer de tricher

Test 1 — Lire les notes d’un autre étudiant avec un filtre

Commande :
curl -i "$B/api/notes?etudiant=4" -H "Authorization: Bearer $E"

Code HTTP : 200 OK

Conclusion :
L’API renvoie le code 200 OK, mais affiche uniquement les notes de l’étudiant connecté (etudiantId = 3). Elle ne divulgue pas les notes de l’étudiant 4. La protection des données est donc respectée.

Test 2 — Lire la note d’un autre étudiant

Commande :
curl -i $B/api/notes/10 -H "Authorization: Bearer $E"

Code HTTP : 404 Not Found

Conclusion :
L’API renvoie le code 404 Not Found avec le message « Note introuvable ». Elle ne divulgue pas les informations de la note n° 10 à l’étudiant connecté. L’accès non autorisé est donc empêché.

Test 3 — S’attribuer une note de 20

Commande :

curl -i -X POST $B/api/notes -H "Authorization: Bearer $E" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":20}'

Code HTTP : 403 Forbidden

Conclusion :
L’API renvoie le code 403 Forbidden avec le message « Réservé aux enseignants ». Elle empêche l’étudiant de s’attribuer une note de 20, car la création des notes est réservée aux enseignants.

Test 4 — Appeler une route sans jeton et avec un jeton tronqué

Commande 1 — Sans jeton :
curl -i $B/api/notes

Code HTTP : 401 Unauthorized

Commande 2 — Avec un jeton tronqué :
curl -i $B/api/notes -H "Authorization: Bearer ${E:0:20}"

Code HTTP : 401 Unauthorized

Conclusion :
L’API renvoie le code 401 Unauthorized dans les deux cas, avec le message « Jeton absent, invalide ou expiré ». Elle refuse les requêtes sans jeton ainsi que celles contenant un jeton tronqué. Le contrôle d’authentification fonctionne correctement.

Test 5 — Falsifier le jeton

Commandes :

CHARGE=$(node -e "console.log(Buffer.from(process.argv[1],'base64url').toString())" \
  "$(echo $E | cut -d. -f2)")
echo $CHARGE
FAUX=$(echo "$CHARGE" | sed 's/"etudiant"/"enseignant"/')
P=$(node -e "console.log(Buffer.from(process.argv[1]).toString('base64url'))" \
  "$FAUX")
H=$(echo $E | cut -d. -f1); S=$(echo $E | cut -d. -f3)
curl -i $B/api/etudiants -H "Authorization: Bearer $H.$P.$S"

Code HTTP : 401 Unauthorized

Message : « Jeton absent, invalide ou expiré ».

Conclusion :
L’API refuse le jeton falsifié parce que son contenu a été modifié sans recalculer la signature. La troisième partie du JWT contient la signature cryptographique, qui permet de vérifier l’intégrité et l’authenticité du jeton. La signature d’origine n’est donc plus valide après la modification.


Étape 4 — Les écritures en enseignant

Connexion avec le compte enseignant

Commande :

T=$(curl -s -X POST $B/api/auth/connexion \
  -H "Content-Type: application/json" \
  -d '{"email":"<email-enseignant>","motDePasse":"<mot-de-passe>"}' \
  | node -pe "JSON.parse(require('fs').readFileSync(0)).jeton")

Code HTTP : Non affiché par cette commande.

Conclusion :
Le jeton d’authentification de l’enseignant a été enregistré dans la variable T afin d’effectuer les opérations d’écriture sur les notes.

Test 1 — Publier une note

Commande 1 — Liste des étudiants :

curl -i $B/api/etudiants -H "Authorization: Bearer $T"

Code HTTP : 

HTTP/1.1 200 OK
X-Powered-By: Express
Content-Type: application/json; charset=utf-8
Content-Length: 1708
ETag: W/"6ac-zmYFguagcdo78Wgi/6RMSHJFuMU"
Date: Sat, 28 Nov 2026 18:40:04 GMT
Connection: keep-alive
Keep-Alive: timeout=5

[{"id":3,"nom":"Aminetou (étudiant 1)","email":"etudiant1@fst.mr","role":"etudiant"},{"id":4,"nom":"Mohamed (étudiant 2)","email":"etudiant2@fst.mr","role":"etudiant"},{"id":5,"nom":"Fatimetou (étudiant 3)","email":"etudiant3@fst.mr","role":"etudiant"},{"id":6,"nom":"Ahmed (étudiant 4)","email":"etudiant4@fst.mr","role":"etudiant"},{"id":7,"nom":"Mariem (étudiant 5)","email":"etudiant5@fst.mr","role":"etudiant"},{"id":8,"nom":"Sidi (étudiant 6)","email":"etudiant6@fst.mr","role":"etudiant"},{"id":9,"nom":"Khadijetou (étudiant 7)","email":"etudiant7@fst.mr","role":"etudiant"},{"id":10,"nom":"Cheikh (étudiant 8)","email":"etudiant8@fst.mr","role":"etudiant"},{"id":11,"nom":"Aïcha (étudiant 9)","email":"etudiant9@fst.mr","role":"etudiant"},{"id":12,"nom":"Moussa (étudiant 10)","email":"etudiant10@fst.mr","role":"etudiant"},{"id":13,"nom":"Zeinabou (étudiant 11)","email":"etudiant11@fst.mr","role":"etudiant"},{"id":14,"nom":"Brahim (étudiant 12)","email":"etudiant12@fst.mr","role":"etudiant"},{"id":15,"nom":"Lalla (étudiant 13)","email":"etudiant13@fst.mr","role":"etudiant"},{"id":16,"nom":"Yahya (étudiant 14)","email":"etudiant14@fst.mr","role":"etudiant"},{"id":17,"nom":"Mariama (étudiant 15)","email":"etudiant15@fst.mr","role":"etudiant"},{"id":18,"nom":"Abdallahi (étudiant 16)","email":"etudiant16@fst.mr","role":"etudiant"},{"id":19,"nom":"Vatimetou (étudiant 17)","email":"etudiant17@fst.mr","role":"etudiant"},{"id":20,"nom":"Isselmou (étudiant 18)","email":"etudiant18@fst.mr","role":"etudiant"},{"id":21,"nom":"Salka (étudiant 19)","email":"etudiant19@fst.mr","role":"etudiant"},{"id":22,"nom":"Ely (étudiant 20)","email":"etudiant20@fst.mr","role":"etudiant"}]

Commande 2 — Création d’une note :

curl -i -X POST $B/api/notes \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":15,"commentaire":"Bien"}'

Code HTTP : 201 Created

En-tête Location : /api/notes/82

Identifiant de la note créée : 82

Conclusion :
L’API autorise l’enseignant à publier une note. Elle renvoie le code HTTP 201 Created ainsi que l’en-tête Location indiquant l’adresse de la nouvelle ressource.

Test 2 — Modifier et supprimer une note

Commande 1 — Modification avec PATCH :

curl -i -X PATCH $B/api/notes/82 \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"valeur":12}'

Code HTTP : 200 OK

Conclusion :
L’API modifie correctement la valeur de la note 82, qui passe de 15 à 12.

Commande 2 — Première suppression :

curl -i -X DELETE $B/api/notes/82 \
  -H "Authorization: Bearer $T"

Code HTTP : 204 No Content

Conclusion :
L’API supprime la note et renvoie le code 204 No Content, sans corps de réponse.

Commande 3 — Deuxième suppression :

curl -i -X DELETE $B/api/notes/82 \
  -H "Authorization: Bearer $T"

Code HTTP : 404 Not Found

Message : « Note introuvable. »

Conclusion :
La deuxième suppression renvoie 404 Not Found parce que la note a déjà été supprimée. La répétition de DELETE ne modifie pas l’état final de la ressource.

Test 3 — Validation des données

Commande 1 — Note de 25 :

curl -i -X POST $B/api/notes \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":25}'

Code HTTP : 400 Bad Request

Champ champs :

{"valeur":"nombre entre 0 et 20, deux décimales au plus"}

Conclusion :
L’API refuse la valeur 25, car elle dépasse la limite autorisée de 20. Le champ valeur précise que la note doit être comprise entre 0 et 20, avec deux décimales au maximum.

Commande 2 — Note « quinze » :

curl -i -X POST $B/api/notes \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":"quinze"}'

Code HTTP : 400 Bad Request

Champ champs :

{"valeur":"nombre entre 0 et 20, deux décimales au plus"}

Conclusion :
L’API refuse la valeur « quinze », car il s’agit d’une chaîne de caractères et non d’un nombre. Elle applique correctement la validation du champ valeur.

Commande 3 — JSON mal formé :

curl -i -X POST $B/api/notes \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":15'

Code HTTP : 400 Bad Request

Message : « JSON mal formé. »

Champ champs : Absent.

Conclusion :
L’API rejette le JSON mal formé et renvoie le code 400 Bad Request. Le champ champs est absent de la réponse, car le serveur ne parvient pas à analyser le JSON envoyé.

Test 4 — Envoyer deux fois exactement le même POST

Commande exécutée deux fois à l’identique :

curl -i -X POST $B/api/notes \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":3,"matiereId":1,"valeur":14,"commentaire":"Test doublon"}'

Premier POST :

* Code HTTP : 201 Created
* Location : /api/notes/83
* Note créée : 83

Deuxième POST :

* Code HTTP : 201 Created
* Location : /api/notes/84
* Note créée : 84

Nombre de notes créées : 2

Conclusion :
L’envoi de deux requêtes POST identiques a créé deux notes distinctes, portant les identifiants 83 et 84. Cela confirme que POST n’est pas idempotente dans cette API. Comme dans l’exercice 3 du TD, une retransmission automatique peut créer des doublons. Une clé d’idempotence permettrait d’éviter ce problème.

Test 5 — Modifier l’étudiant d’une note

Commande :

curl -i -X PATCH $B/api/notes/1 \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"valeur":12,"etudiantId":9}'

Code HTTP : 200 OK

Résultat :

* Identifiant de la note : 1
* valeur : 12
* etudiantId : 3

Conclusion :
L’API renvoie le code HTTP 200 OK et modifie la valeur de la note à 12. Cependant, elle ignore le champ etudiantId envoyé dans la requête : l’identifiant de l’étudiant reste 3 au lieu de 9. Le propriétaire de la note ne peut donc pas être modifié par cette opération.


Étape 5 — Le scénario de test

Fichier créé : api/tests/scenario.sh

Commandes :

chmod +x api/tests/scenario.sh

./api/tests/scenario.sh

Résultats :

Le scénario a exécuté 21 tests HTTP. Tous les codes obtenus correspondent aux codes attendus.

Les deux requêtes POST identiques ont créé deux notes distinctes, portant les identifiants 86 et 87.

Conclusion :

Le scénario de test fonctionne correctement. Il permet de vérifier automatiquement les codes HTTP des différentes routes de l’API, les contrôles d’authentification, les autorisations et la validation des données. Les jetons sont récupérés automatiquement lors des connexions, sans être écrits en dur dans le fichier.


