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




TP 6 — Séances 5 et 6 : Temps réel, MVC et Java EE

Étape 0 — Préparer le projet Java

Commandes exécutées :

* git status
* java -version
* mvn -v
* Création de l’arborescence api/java/.
* Création de pom.xml et de .gitignore.
* mvn -q dependency:go-offline

Résultats observés :

Le dépôt était initialement propre. Java 25.0.4 était installé. Maven était d’abord absent, puis a été installé. La commande mvn -q dependency:go-offline s’est terminée avec un code de sortie 0.

Questions :

Pourquoi l’emballage WAR ? Le format WAR permet de regrouper et de déployer une application web Java dans un conteneur de Servlets comme Jetty ou Tomcat.

Qui fournit les bibliothèques ? La dépendance jakarta.servlet-api, déclarée en provided, est fournie à l’exécution par le conteneur. Les dépendances JSTL, qui ne sont pas en provided, sont intégrées dans le WAR avec l’application.

Étape 1 — Ranger mes-notes.html en MVC

Travail effectué :

Le fichier JavaScript initial a été réparti en trois composants :

* modele-notes.js : gestion des données et des règles métier.
* vue-notes.js : création et modification des éléments HTML.
* controleur-notes.js : coordination du modèle, de la vue et des événements.

Une bannière #banniere a été ajoutée à mes-notes.html. L’ancien fichier site/js/notes.js a été supprimé avec git rm.

Vérifications :

Les commandes suivantes n’ont affiché aucun résultat :

grep -n "document" site/js/modele-notes.js

grep -n "appeler" site/js/vue-notes.js

Les cartes des notes se sont affichées après la réorganisation MVC.

Question :

La règle « une note inférieure à 10 est insuffisante » a été placée dans le modèle, dans estInsuffisante(), car elle relève de la logique métier. Le texte « (insuffisant) » a été placé dans la vue, car il concerne l’affichage. Cette séparation permet de modifier la présentation sans modifier la règle métier.

Étape 2 — Recevoir les notes en direct avec SSE

Travail effectué :

Le contrôleur utilise EventSource pour écouter les événements note.publiee. Lorsqu’une nouvelle note arrive, elle est ajoutée au modèle, les cartes sont actualisées et une bannière est affichée pendant cinq secondes.

Test 1 — Publication pour un autre étudiant :

Une nouvelle note publiée pour etudiant1 est apparue dans sa page sans rechargement. Une note publiée pour un autre étudiant n’est pas apparue chez etudiant1.

Conclusion : Le filtrage des notes est effectué par l’API. C’est essentiel pour la confidentialité, car un filtrage effectué uniquement par le navigateur laisserait les données des autres étudiants parvenir au client.

Test 2 — EventSource et polling :

Une requête GET /api/flux?jeton=… a été observée dans l’onglet Réseau. Cependant, les en-têtes de réponse n’étaient pas accessibles lors des vérifications effectuées. Le Content-Type: text/event-stream attendu n’a donc pas été confirmé visuellement.

La connexion SSE reste normalement ouverte pour recevoir les événements du serveur sans envoyer des requêtes périodiques. Un polling toutes les cinq secondes pendant une heure enverrait :

3600 / 5 = 720 requêtes

Test 3 — Reconnexion :

Après l’arrêt de l’API, le message « Connexion au direct perdue, nouvelle tentative… » est apparu. Des requêtes flux en échec ont été observées.

Le retour automatique à une connexion fonctionnelle après redémarrage de l’API n’a pas été confirmé. Ce test reste donc partiellement vérifié.

Étape 3 — Le jeton dans l’URL

Manipulation :

Le jeton d’authentification était présent dans l’adresse GET /api/flux?jeton=…, visible dans les traces de l’API et les outils du navigateur.

Une requête a été testée avec curl et un en-tête Authorization: Bearer.

Résultat observé : HTTP 401 Unauthorized.

Résultat attendu : HTTP 200 OK avec les notes de l’étudiant.

La lecture des notes à l’aide du jeton récupéré n’a donc pas été démontrée au cours de cette manipulation.

Risque : Un jeton placé dans une URL peut être enregistré dans les journaux des serveurs, des proxys et certains outils de surveillance. Une personne qui le récupère et qui dispose d’un jeton valide peut usurper la session correspondante.

Solutions proposées :

* Utiliser un cookie sécurisé avec les attributs HttpOnly et SameSite.
* Utiliser un ticket à usage unique ayant une durée de validité de quelques secondes.

La rubrique « Temps réel » a été ajoutée à SECURITE.md.

Validation de la séance 5 :

Commit : 503188e — « Séance 5 : MVC et alerte en direct ».

Tag créé : v5-site.

Étape 4 — La base de données H2

Travail effectué :

La classe Base, annotée @WebListener, implémente ServletContextListener. Elle crée une base H2 en mémoire à l’aide de JDBC, avec les tables matiere et note, cinq matières et cinq notes initiales.

Difficulté rencontrée :

Le premier lancement de mvn jetty:run a échoué avec le message release version 17 not supported. La commande javac était absente. Après installation du JDK, javac -version a indiqué la version 25.

Résultats observés :

Jetty 12.0.16 a démarré sur le port 8080. Les messages [Base] prête et Started sont apparus.

À l’ouverture de la racine http://localhost:8080/, Jetty a affiché une page Directory: / avec le dossier WEB-INF/, et non le 404 annoncé comme résultat attendu.

Questions :

Qui appelle contextInitialized() ? Le conteneur Jetty crée et initialise automatiquement le listener déclaré avec @WebListener, puis appelle sa méthode contextInitialized() au démarrage de l’application.

Que se passerait-il sans DB_CLOSE_DELAY=-1 ? La base H2 en mémoire serait supprimée après la fermeture de la dernière connexion. Ses tables et ses données seraient perdues.

Étape 5 — Première Servlet : GET /api/matieres

Travail effectué :

La classe MatieresServlet, annotée @WebServlet("/api/matieres"), renvoie les matières en JSON à partir d’une requête JDBC avec PreparedStatement.

Commande :

curl -i http://localhost:8080/api/matieres

Résultats observés :

* HTTP 200 OK.
* Content-Type: application/json;charset=utf-8.
* Affichage des cinq matières, avec les accents corrects.
* Messages [MatieresServlet] init() et [MatieresServlet] requête n° 1.

Questions :

1. Que manque-t-il pour respecter le contrat de l’API fournie ?

Notre API ne vérifie pas encore le jeton d’authentification et ne contrôle pas les autorisations d’accès.

2. Quand init() est-elle appelée ?

Lors du test, le message init() est apparu au premier appel de la route. La Servlet a donc été initialisée lors de sa première utilisation.

3. Que se passe-t-il avec 100 requêtes concurrentes ?

La commande utilisée était :

for i in $(seq 100); do curl -s -o /dev/null http://localhost:8080/api/matieres & done; wait

Le dernier compteur observé était 101, en comptant la requête initiale.

Une même instance de Servlet peut traiter plusieurs requêtes avec plusieurs threads. Le nombre exact de threads simultanés n’a pas été mesuré.

L’opération compteur++ n’est pas atomique. Même si le résultat observé était 101, ce résultat n’est pas garanti en situation de concurrence.

Stocker l’utilisateur connecté dans un attribut partagé de la Servlet serait dangereux : différentes requêtes pourraient écraser cet attribut et provoquer une fuite de données entre utilisateurs.

4. Quelle méthode apparaît à l’arrêt ?

Après Ctrl+C, le message [MatieresServlet] destroy() est apparu. Cela confirme l’appel de destroy() à l’arrêt de la Servlet.

Étape 6 — Injection SQL et couche DAO

Version vulnérable :

La première version de NotesServlet concaténait directement le paramètre etudiant dans une requête SQL exécutée avec Statement.

Résultats observés avant correction :

Paramètre	Code HTTP	Résultat
3	200	Deux notes de l’étudiant 3
abc	500	Erreur SQL révélant notamment Column "ABC" not found
3 OR 1=1	200	Les cinq notes de plusieurs étudiants
0 UNION SELECT 1,2,3,4,CURRENT_USER	200	Une ligne avec commentaire = "SA"

Questions sur l’attaque :

1. Que révèle l’erreur avec abc ?

Elle révèle des détails sur le moteur SQL, le nom des colonnes et la structure de la requête. Ces informations peuvent aider un attaquant à élaborer d’autres injections.

2. Quelle requête est réellement exécutée avec 3 OR 1=1 ?

SELECT id, etudiant_id, matiere_id, valeur, commentaire FROM note WHERE etudiant_id = 3 OR 1=1

La condition 1=1 étant toujours vraie, la requête renvoie les cinq notes de tous les étudiants.

3. Que contient le commentaire après l’UNION ?

Le champ commentaire contenait SA, le nom de l’utilisateur SQL de la base H2. Un attaquant pourrait tenter d’extraire d’autres informations auxquelles ce compte a accès.

Correction appliquée :

Une classe NoteDao a été créée pour centraliser les requêtes SQL sur les notes. Elle utilise des PreparedStatement avec des paramètres ? et les méthodes setInt(), setDouble() et setString().

NotesServlet convertit désormais le paramètre avec Integer.parseInt(). Elle renvoie 400 pour les paramètres invalides et un message neutre en cas d’erreur interne.

Résultats observés après correction :

Paramètre	Code HTTP
3	200
abc	400
3 OR 1=1	400
UNION SELECT	400

Questions sur la correction :

Pourquoi setInt() ne peut-il pas devenir du SQL ?

PreparedStatement sépare la structure SQL des valeurs des paramètres. La valeur fournie par setInt() est interprétée comme une donnée entière, et non comme une instruction SQL.

Un NoteDao comme attribut de Servlet est-il dangereux ?

Dans notre implémentation, NoteDao ne conserve pas de connexion JDBC ni d’état utilisateur partagé. Les connexions et les variables de traitement sont créées localement pour chaque appel. Le partage de cet objet DAO n’introduit donc pas le même risque que le partage d’un compteur mutable ou d’un utilisateur connecté.

Étape 7 — Une page JSP en MVC

Travail effectué :

Création de ReleveServlet pour contrôler les requêtes, utilisation de NoteDao pour les données et création de /WEB-INF/releve.jsp pour l’affichage HTML.

Difficulté rencontrée :

Une erreur de compilation est apparue à cause d’un multi-catch combinant NumberFormatException et IllegalArgumentException. Elle a été corrigée en utilisant seulement catch (IllegalArgumentException e).

Résultats observés :

* La page /releve?etudiant=3 s’est affichée.
* Elle contenait initialement deux notes.
* Une note 16/20 a été ajoutée avec succès et affichée dans le tableau.
* Après suppression de max="20" dans l’inspecteur, une tentative d’ajout de 25/20 a produit un POST /releve avec le code 400.
* L’accès direct à /WEB-INF/releve.jsp a produit 404.

Questions :

1. Post/Redirect/Get :

Le contrôleur utilise sendRedirect() après un ajout valide, afin que le navigateur affiche le relevé par une requête GET. Cela évite qu’un rafraîchissement F5 répète automatiquement le POST et crée une note en double.

Le comportement exact de la boîte de dialogue du navigateur après F5 n’a pas été confirmé séparément.

2. Pourquoi placer la JSP dans WEB-INF ?

Un accès direct à /WEB-INF/releve.jsp a renvoyé 404. Le dossier WEB-INF protège les vues contre l’accès direct depuis le navigateur. Seule la Servlet peut transmettre les données à la JSP et effectuer un forward() interne.

3. XSS côté serveur :

Charge utilisée :

<img src=x onerror="alert('XSS')">

Avant correction, la fenêtre XSS est apparue lorsque le commentaire était affiché avec ${n.commentaire}.

Cette expression JSP n’échappait donc pas automatiquement le HTML.

Après remplacement par <c:out value="${n.commentaire}"/>, le commentaire a été affiché comme du texte ordinaire, sans exécution du JavaScript.

Cette correction a été documentée dans SECURITE.md.

4. Que simplifierait JSF ?

JSF prendrait en charge une partie de la gestion des formulaires, de la conversion des valeurs, de leur validation, de l’affichage des erreurs et de la liaison entre les composants de l’interface et les objets Java. Cela réduirait le code manuel des Servlets et des pages JSP.

Étape 8 — Le fichier WAR

Commandes :

mvn -q package

unzip -l target/mes-notes-api-1.0.war

Résultats observés :

La construction Maven s’est terminée sans erreur visible. L’archive WAR contenait 22 entrées, notamment :

* Les cinq classes Java compilées dans WEB-INF/classes/.
* h2-2.3.232.jar.
* gson-2.11.0.jar.
* Les bibliothèques JSTL.
* WEB-INF/releve.jsp.

Questions :

Pourquoi jakarta.servlet-api est-elle absente du WAR ?

Elle est déclarée avec la portée Maven provided. Le conteneur de Servlets la fournit à l’exécution.

Où déposer le WAR sur Tomcat ?

Dans le dossier webapps/ de Tomcat, afin que le serveur déploie l’application.

Étape 9 — Scénario de test et livrable

Travail effectué :

Un nouveau bloc de tests a été ajouté à api/tests/scenario.sh pour tester l’API Java sur http://localhost:8080.

Les tests couvraient :

* GET /api/matieres : 200 attendu.
* GET /api/notes?etudiant=3 : 200 attendu.
* GET /api/notes?etudiant=abc : 400 attendu.
* Les deux tentatives d’injection SQL : 400 attendu pour chacune.
* GET /releve?etudiant=3 : 200 attendu.
* GET /WEB-INF/releve.jsp : 404 attendu.
* POST /releve avec une note de 25 : 400 attendu.
* POST /releve avec une note valide : 302 attendu.

Résultat observé :

Erreurs TP 6 : 0

Le scénario a donc validé les neuf tests de l’API Java.

Sécurité :

Les rubriques « Injection SQL », « XSS côté serveur », « Temps réel » et « Notre API : reste à faire » ont été documentées dans SECURITE.md.

L’API Java accepte encore les requêtes sans jeton d’authentification, contrairement à l’API fournie qui renvoie normalement 401 en cas d’absence de jeton. L’authentification et les autorisations restent donc à implémenter.

Git :

La commande git check-ignore api/java/target/ a renvoyé api/java/target/, confirmant que les fichiers de construction Maven sont exclus du suivi Git.

Les commandes de commit, de création du tag et de publication ont été exécutées. Après deux échecs d’authentification GitHub, l’envoi a réussi.

Les tags v5-site et v6-servlet ont été publiés sur le dépôt distant.

Conclusion :

Les composants MVC, l’API Java, les Servlets, JDBC, le DAO, la JSP, la construction WAR et le scénario de test ont été réalisés. Les vulnérabilités SQL Injection et XSS ont été reproduites puis corrigées.

Les points non entièrement vérifiés restent la reconnexion SSE automatique et la démonstration d’un accès HTTP 200 avec le jeton récupéré dans l’URL, qui avait retourné HTTP 401 durant la manipulation.





# TP 7 — Séance 7 : Spring Boot et JPA

## Objectif

Réécrire l'API Java du TP 6 avec Spring Boot, Spring MVC et Spring Data JPA, tout en conservant le même contrat HTTP. La nouvelle API fonctionne sur le port 8081, indépendamment de l'ancienne API sur le port 8080.

Les observations ci-dessous correspondent aux tests réellement effectués. Les résultats théoriques sont distingués des résultats observés.

## Étape 0 — Création du projet

Le projet Maven a été généré avec Spring Initializr, en utilisant Spring Boot 4.2.0, Java 25, le groupe mr.fst et le paquet mr.fst.mesnotes.

Dépendances sélectionnées :
- Spring Web
- Spring Data JPA
- H2 Database
- Validation

Le fichier application.properties contient :
- spring.application.name=mes-notes-spring
- server.port=8081
- spring.datasource.url=jdbc:h2:mem:mesnotes
- spring.jpa.hibernate.ddl-auto=create-drop
- spring.jpa.show-sql=true
- spring.jpa.defer-datasource-initialization=true

Commande :
./mvnw spring-boot:run

Résultat observé :
Tomcat started on port 8081.
L'application MesNotesSpringApplication a démarré avec succès.

Question 1 — Où se trouve le serveur par rapport à Jetty du TP 6 ?

Le serveur Tomcat est intégré à l'application Spring Boot, contrairement à Jetty du TP 6, lancé séparément.

Commande :
./mvnw dependency:tree | grep -i tomcat

Résultat observé :
Présence de spring-boot-starter-tomcat 4.2.0 et de tomcat-embed-core 11.0.27.

Question 2 — Que regroupe @SpringBootApplication ?

Cette annotation regroupe @SpringBootConfiguration, @EnableAutoConfiguration et @ComponentScan. Elle configure l'application, active la configuration automatique et détecte les composants Spring dans les paquets concernés.

Question 3 — Rôle de chaque propriété et remplacement de Base

spring.application.name définit le nom de l'application.
server.port définit le port HTTP.
spring.datasource.url configure la base H2 en mémoire.
spring.jpa.hibernate.ddl-auto=create-drop demande à Hibernate de créer le schéma au démarrage et de le supprimer à l'arrêt.
spring.jpa.show-sql affiche les requêtes SQL.
spring.jpa.defer-datasource-initialization permet d'exécuter data.sql après la création du schéma Hibernate.

Hibernate et JPA remplacent la création manuelle des tables effectuée par la classe Base du TP 6. Le fichier data.sql fournit les données initiales.

## Étape 1 — Les entités

Les classes Matiere et Note ont été créées avec @Entity.

Matiere possède un identifiant défini manuellement, un code unique et obligatoire de longueur maximale 10, un intitulé obligatoire de longueur maximale 80 et un coefficient.

Note possède un identifiant généré automatiquement, un identifiant d'étudiant obligatoire, une valeur, un commentaire de longueur maximale 500 et une relation @ManyToOne vers Matiere.

Les deux entités disposent d'un constructeur sans argument protected, nécessaire à JPA pour instancier les entités sans rendre ce constructeur inutilement public.

Résultat observé :
Hibernate a généré les tables matiere et note ainsi qu'une contrainte de clé étrangère reliant note.matiere_id à matiere.id.

Question — D'où viennent les noms etudiant_id et matiere_id ?

etudiant_id provient de la conversion automatique du nom de propriété Java etudiantId vers le nom de colonne SQL. matiere_id est défini explicitement par @JoinColumn(name = "matiere_id").

Question — Que produit @ManyToOne ?

Cette annotation définit une relation plusieurs-vers-un : plusieurs notes peuvent appartenir à une même matière. Une clé étrangère est créée dans la table note.

Question — Que deviennent les données après redémarrage ?

Avec la base H2 en mémoire et create-drop, les données ajoutées pendant l'exécution ne sont pas conservées après l'arrêt. Au redémarrage, les tables sont recréées et les données initiales de data.sql sont réinsérées.

Comparaison avec TP 6 :
Dans le TP 6, le schéma était créé manuellement par JDBC dans Base.java. Dans le TP 7, Hibernate génère les tables à partir des entités et de leurs annotations.

## Étape 2 — Les repositories

MatiereRepository et NoteRepository étendent JpaRepository.

Question — Qui crée leur implémentation et quand ?

Spring Data JPA crée automatiquement les implémentations des repositories lors de l'initialisation de l'application.

Résultat observé :
Found 2 JPA repository interfaces.

La méthode findByEtudiantIdOrderById permet de rechercher les notes d'un étudiant et de les trier par identifiant.

Test volontaire :
Le nom a été modifié en findByEtudiantIddOrderById.

Résultat observé :
Le démarrage a échoué avec BeanCreationException, QueryCreationException et PropertyReferenceException.

Message :
No property 'etudiantIdd' found for type 'Note'; Did you mean 'etudiantId'?

Conclusion :
Spring Data JPA vérifie les propriétés utilisées dans les noms des méthodes dérivées. Après correction du nom, l'application a redémarré.

Question — Différence entre JPQL et SQL ?

JPQL interroge les entités Java et leurs attributs. SQL interroge directement les tables et leurs colonnes.

Question — Le paramètre :id protège-t-il de l'injection SQL ?

Le paramètre :id est lié comme une valeur et n'est pas concaténé au texte de la requête. Cela empêche son interprétation comme du code SQL dans cet usage.

## Étape 3 — Premier contrôleur

MatiereController utilise @RestController, @RequestMapping et @GetMapping. Il reçoit MatiereRepository par injection de dépendances.

Commande :
curl -i http://localhost:8081/api/matieres

Résultats observés :
- Controller dans mr.fst.mesnotes : HTTP 200.
- Controller déplacé dans mr.fst.autre : HTTP 404.
- Controller replacé dans mr.fst.mesnotes : HTTP 200.

Question — Qui crée le repository injecté ?

Spring Data JPA crée son implémentation, puis Spring l'injecte automatiquement dans le constructeur de MatiereController.

Question — Pourquoi obtient-on 404 après déplacement ?

Le Component Scan de l'application démarre dans mr.fst.mesnotes et couvre ses sous-paquets. mr.fst.autre se trouve hors de ce périmètre. Le contrôleur n'est donc plus détecté.

Comparaison avec MatieresServlet :
Spring MVC évite la gestion manuelle de HttpServlet, doGet(), du mapping des servlets et de la sérialisation des réponses JSON.

## Étape 4 — Lire les notes

Les classes NoteVue, NoteService et NoteController ont été créées.

Commandes et résultats observés :

GET /api/notes?etudiant=3 :
Deux notes retournées, de valeurs 15.5 et 9.0.

GET /api/notes/1 :
La note numéro 1 est retournée avec etudiantId=3, matiereId=1 et valeur=15.5.

GET /api/etudiants/3/moyenne :
{"moyenne":12.25,"admis":true}

Calcul :
(15.5 × 3 + 9 × 3) / (3 + 3) = 12.25.

Test demandé — Retourner Note directement au lieu de NoteVue

Résultat observé :
HTTP 200. Le JSON contient un objet matiere complet, au lieu du simple champ matiereId.

Après restauration de NoteVue :
HTTP 200 et retour au JSON initial avec matiereId=1.

Question — Pourquoi utiliser un DTO ?

Le DTO permet de contrôler les informations exposées, d'éviter de révéler directement les relations de persistance et de stabiliser le contrat de l'API.

Question — Rôle des couches

Controller : reçoit les requêtes HTTP et produit les réponses.
Service : contient la logique métier.
Repository : assure l'accès aux données avec JPA.

## Étape 5 — Publier, corriger et supprimer

NouvelleNote est un record utilisant les annotations Bean Validation. Correction est un record destiné au PATCH.

Tests réalisés :
- POST /api/notes : HTTP 201, Location: /api/notes/6.
- PATCH /api/notes/6 avec valeur=16 : HTTP 200.
- GET /api/notes/6 : HTTP 200, valeur=16.0.
- DELETE /api/notes/6 : HTTP 204.
- Deuxième DELETE /api/notes/6 avant la gestion globale des erreurs : HTTP 500.

Test PATCH avec un champ supplémentaire :
PATCH /api/notes/1 avec {"valeur":12,"etudiantId":9}.

Résultat observé :
HTTP 200. La valeur est devenue 12.0, mais etudiantId est resté égal à 3.

Conclusion :
Seul le champ valeur est modifié par la méthode de correction. L'identifiant de l'étudiant n'est pas modifié.

Question — À quoi sert @Transactional et pourquoi save() n'est-il pas nécessaire ?

@Transactional ouvre une transaction de persistance. Hibernate détecte les changements effectués sur une entité gérée et peut générer un UPDATE automatiquement lors de la synchronisation avec la base. Ce mécanisme s'appelle le Dirty Checking.

Test sans @Transactional :
- PATCH /api/notes/1 : HTTP 200, valeur=13.0.
- GET /api/notes/1 : HTTP 200, valeur=15.5.

Résultat :
La modification apparaissait dans la réponse PATCH, mais n'était pas conservée en base.

Après restauration de @Transactional :
- PATCH /api/notes/1 : HTTP 200, valeur=13.0.
- GET /api/notes/1 : HTTP 200, valeur=13.0.

Conclusion :
La persistance automatique de la modification a été démontrée avec @Transactional.

## Étape 6 — Gestion des erreurs

Une classe GestionErreurs annotée @RestControllerAdvice et une exception DonneeInvalide ont été créées.

Résultats observés :

- GET /api/notes?etudiant=abc : HTTP 400, requete_invalide.
- GET /api/notes?etudiant=3 OR 1=1 : HTTP 400, requete_invalide.
- GET /api/notes/999 : HTTP 404, introuvable.
- POST avec valeur=25 : HTTP 400, validation.
- POST avec matiereId=99 : HTTP 400, donnee_invalide.
- POST avec JSON mal formé : HTTP 400, requete_invalide.

Les réponses utilisent les champs erreur, message et champs.

Question — Pourquoi la tentative OR 1=1 est-elle refusée ?

Spring MVC tente de convertir le paramètre etudiant en Long. La valeur contenant OR 1=1 n'est pas un entier valide. Elle est rejetée avant l'exécution de la requête JPA.

Question — Et si le paramètre était un String ?

La conversion numérique ne rejetterait plus automatiquement cette valeur. Il faudrait valider l'entrée et éviter toute concaténation de données utilisateur dans une requête SQL. Les paramètres liés restent nécessaires.

Question — Pourquoi ne pas exposer les Stack Traces ?

Elles peuvent révéler des informations internes sur l'application, son code et ses dépendances. Les réponses testées utilisent des messages contrôlés sans trace de pile Java.

## Étape 7 — Observer le SQL Hibernate

Avant optimisation, la consultation des notes de l'étudiant 3 a montré trois SELECT associés au chargement des notes et des deux matières.

Après modification du repository avec JOIN FETCH, un seul SELECT a été observé pour ce même endpoint.

Résultat :
Avant : 3 SELECT.
Après : 1 SELECT.

Le nombre de requêtes observées a diminué de deux, soit environ 66,7 %.

Question 1 — Qu'est-ce que le problème N+1 ?

Le problème N+1 apparaît lorsqu'une première requête récupère N entités, puis que N requêtes supplémentaires sont exécutées pour charger leurs associations.

Question 2 — Que se passe-t-il avec 30 notes dans 30 matières différentes ?

Résultat théorique, non testé :
Sans optimisation, le chargement peut nécessiter 31 SELECT : un pour les notes et trente pour les matières. Avec JOIN FETCH, un seul SELECT peut suffire pour récupérer les notes et leurs matières.

Question 3 — Quelle différence entre EAGER et LAZY ?

EAGER correspond au chargement immédiat d'une association.
LAZY correspond à un chargement différé, lorsque l'association doit être utilisée.

Par défaut, @ManyToOne est EAGER et @OneToMany est LAZY.

Conclusion :
JOIN FETCH permet de contrôler explicitement le chargement des associations et de réduire le nombre d'accès à la base.

## Étape 8 — Tests et livrables

La variable B3=http://localhost:8081 a été ajoutée à api/tests/scenario.sh, ainsi que des tests de lecture, de gestion des erreurs et de cycle de vie d'une note.

Résultats observés lors des tests exécutés directement dans le terminal :

Lecture :
- GET matières : 200.
- GET notes étudiant 3 : 200.
- GET moyenne étudiant 3 : 200.

Erreurs :
- Étudiant invalide : 400.
- Note inexistante : 404.
- Valeur 25 : 400.
- JSON mal formé : 400.

Cycle de vie :
- POST : 201, note créée avec ID 6.
- PATCH : 200.
- DELETE : 204.
- DELETE répété : 404.

Ces tests TP 7 ont été exécutés directement. Le scénario complet scenario.sh, qui contient également les tests précédents, n'a pas encore été validé en une seule exécution.

Comparaison du nombre de lignes Java :

Commande :
wc -l api/java/src/main/java/mr/fst/mesnotes/*.java api/spring/src/main/java/mr/fst/mesnotes/*.java

Résultats :
- TP 6 : 309 lignes, 5 fichiers Java.
- TP 7 : 435 lignes, 13 fichiers Java.

Le nombre total de lignes est plus élevé dans notre projet Spring Boot, notamment en raison des couches supplémentaires, des DTO et de la gestion des erreurs.

Comparaison technique :

TP 6 :
Servlets, JDBC, DAO, construction manuelle de certaines requêtes et gestion explicite des réponses HTTP.

TP 7 :
Spring MVC, Spring Data JPA, Hibernate, injection de dépendances, validation déclarative, DTO et gestion centralisée des exceptions.

La nouvelle organisation sépare davantage les responsabilités et automatise plusieurs opérations techniques.

Sécurité :

Test :
POST /api/notes sans en-tête Authorization ni jeton JWT.

Résultat observé :
HTTP 201 Created, avec création de la note numéro 7.

Conclusion :
L'API Spring Boot accepte encore une modification des notes sans authentification. La validation des données et les paramètres JPA ne remplacent pas l'authentification ni le contrôle des autorisations.

Les protections du framework et les limites de sécurité ont été ajoutées à SECURITE.md.

## Conclusion générale

Le TP 7 a permis de reconstruire l'API de gestion des notes avec Spring Boot, Spring MVC, JPA et Hibernate.

Les tests ont démontré le fonctionnement des repositories, de l'injection de dépendances, des contrôleurs REST, des DTO, des transactions, de la validation et de la gestion des erreurs.

L'optimisation JOIN FETCH a réduit le nombre de requêtes SELECT pour le chargement des notes et matières associées.

La principale amélioration de sécurité restant à réaliser est l'authentification des utilisateurs et le contrôle des autorisations selon leurs rôles.
