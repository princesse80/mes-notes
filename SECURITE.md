# Registre des failles

## Acteurs

### Acteurs légitimes
- Étudiants : consultation des notes et moyennes.
- Enseignants : saisie et modification des notes.
- Administrateurs : gestion du système et des comptes.

### Attaquants potentiels
- Étudiant malveillant.
- Personne extérieure non autorisée.
- Enseignant ou administrateur malveillant.

## Biens à protéger

Du plus au moins sensible :

1. Mots de passe et jetons d'authentification.
2. Notes et résultats des étudiants.
3. Données personnelles des utilisateurs.
4. Comptes et droits d'accès.
5. Disponibilité de l'application.

## Points d'entrée

- Page de connexion.
- Formulaires de saisie.
- Endpoints de l'API.
- URL et paramètres.
- Dépendances installées avec npm.

## Trois scénarios d'attaque

1. Un étudiant essaie de consulter les notes d'un autre étudiant sans autorisation.
2. Un attaquant essaie de voler des identifiants en utilisant une fausse page Web.
3. Un utilisateur malveillant essaie d'injecter du JavaScript dans un commentaire pour attaquer d'autres utilisateurs.

## Risque lié à npm install

La commande npm install télécharge des dépendances externes.
Un paquet malveillant ou compromis pourrait contenir du code dangereux
et exécuter des scripts lors de son installation.


Ce que l’API fournie refuse

1. Accès aux notes d’un autre étudiant par filtre

Requête : GET /api/notes?etudiant=4

Code HTTP : 200 OK

Résultat : L’API renvoie uniquement les notes de l’étudiant connecté (etudiantId = 3), malgré le filtre demandant l’étudiant 4.

Conclusion : L’API empêche la divulgation des notes d’un autre étudiant.

2. Accès à une note d’un autre étudiant

Requête : GET /api/notes/10

Code HTTP : 404 Not Found

Conclusion : L’API ne divulgue pas la note demandée et renvoie « Note introuvable ».

3. Attribution d’une note par un étudiant

Requête : POST /api/notes avec une valeur de 20

Code HTTP : 403 Forbidden

Conclusion : L’API refuse la création d’une note par un étudiant. Cette opération est réservée aux enseignants.

4. Accès sans jeton ou avec un jeton tronqué

Requête : GET /api/notes

Sans jeton : 401 Unauthorized

Avec un jeton tronqué : 401 Unauthorized

Conclusion : L’API refuse les requêtes sans authentification valide.

5. Falsification du jeton JWT

Requête : GET /api/etudiants avec un jeton dont le rôle a été modifié de « etudiant » à « enseignant », tout en conservant la signature d’origine.

Code HTTP : 401 Unauthorized

Conclusion : L’API refuse le jeton falsifié, car sa signature ne correspond plus à son contenu. Elle protège ainsi l’intégrité et l’authenticité du jeton.


Séances 3 et 4 — HTML5, CSS3, JavaScript et l’API

Partie 1 — Étape 2 : Validation des formulaires

Test effectué : Envoi d’une note de valeur 25.

Code HTTP obtenu : 400 Bad Request.

Conclusion : La validation HTML côté navigateur peut être contournée en supprimant l’attribut max. Cependant, l’API refuse la valeur 25 avec le code HTTP 400. La validation côté serveur est donc indispensable, car les contrôles HTML ne suffisent pas à garantir la sécurité des données.



XSS — Attaque et correction

Charge utilisée :

<img src=x onerror="alert('Jeton volé : ' + sessionStorage.getItem('jeton'))">

Victime : L’étudiant qui consulte ses notes.

Jeton exposé : Le jeton d’authentification de l’étudiant, lu depuis sessionStorage et affiché dans une fenêtre d’alerte. Aucun envoi vers un serveur externe n’a été effectué pendant le test.

Correction : Remplacement de innerHTML par createElement(), textContent et replaceChildren() dans notes.js. Après correction, le commentaire s’affiche comme du texte et le script ne s’exécute plus.

Commit de correction : 85814c2


TP 6 — Temps réel : jeton dans l’URL

Risque : Le jeton d’authentification est transmis dans l’URL de la connexion SSE (/api/flux?jeton=…). Il peut être récupéré par une personne ayant accès aux journaux du serveur, ce qui permettrait d’usurper l’identité de l’étudiant.

Où l’URL peut être enregistrée : Dans les journaux du serveur, les journaux des proxys et les outils de surveillance réseau.

Solutions :

1. Utiliser un cookie sécurisé avec les attributs HttpOnly et SameSite.
2. Utiliser un ticket à usage unique valable seulement quelques secondes.

Test effectué : Une requête curl a été envoyée avec un jeton récupéré dans les journaux de l’API. Le code HTTP observé était 401 Unauthorized, au lieu de 200 OK attendu. La lecture des notes avec ce jeton n’a donc pas été démontrée.


TP 6 — XSS côté serveur (JSP)

Charge utilisée : <img src=x onerror="alert('XSS')">

Vulnérabilité : Le commentaire était affiché dans releve.jsp avec ${n.commentaire}, sans échappement HTML.

Victime : L’utilisateur qui consulte le relevé de notes.

Résultat observé avant correction : Une fenêtre d’alerte « XSS » est apparue, ce qui prouve l’exécution du JavaScript.

Correction : Remplacement de ${n.commentaire} par <c:out value="${n.commentaire}"/>.

Résultat observé après correction : Le commentaire HTML est affiché comme du texte ordinaire, sans exécution du script.



TP 6 — Injection SQL

Route vulnérable : GET /api/notes?etudiant=…

Charges testées : abc, 3 OR 1=1 et 0 UNION SELECT 1,2,3,4,CURRENT_USER.

Résultats avant correction :

* etudiant=abc : HTTP 500, divulgation de détails SQL.
* 3 OR 1=1 : HTTP 200, accès aux cinq notes de plusieurs étudiants.
* UNION SELECT : HTTP 200, divulgation de l’utilisateur de la base de données (SA) dans le champ commentaire.

Correction : Création de NoteDao avec des PreparedStatement et des paramètres ? renseignés par setInt(). Dans NotesServlet, conversion du paramètre avec Integer.parseInt(), réponse HTTP 400 pour les paramètres invalides et message neutre en cas d’erreur interne.

Résultats après correction : Les quatre tests donnent respectivement HTTP 200, 400, 400 et 400.

Commit de correction : À compléter après création du commit de la séance 6.



TP 6 — Notre API : reste à faire

Notre API Java ne vérifie pas encore les jetons d’authentification. Une requête envoyée sans jeton peut accéder aux routes /api/matieres et /api/notes.

Contrairement à l’API fournie, qui renvoie HTTP 401 lorsqu’un jeton est absent ou invalide, notre API ne protège pas encore l’accès aux données.

Amélioration nécessaire : Implémenter l’authentification et le contrôle des autorisations avant de permettre l’accès aux notes.




## TP 7 — Sécurité de l'API Spring Boot

### Protections apportées par le framework

- Spring MVC vérifie la conversion des paramètres HTTP vers les types Java attendus.
- Bean Validation refuse les notes invalides, notamment une valeur supérieure à 20.
- Spring Data JPA utilise des paramètres liés, ce qui évite de construire les requêtes SQL par concaténation.
- @RestControllerAdvice permet de retourner des réponses d'erreur contrôlées sans exposer de trace de pile Java dans les réponses testées.

### Tests réalisés

- GET /api/notes?etudiant=abc : HTTP 400.
- GET /api/notes?etudiant=3 OR 1=1 : HTTP 400.
- GET /api/notes/999 : HTTP 404.
- POST avec valeur=25 : HTTP 400.
- POST avec matiereId=99 : HTTP 400.
- POST avec JSON mal formé : HTTP 400.

### Vulnérabilité restante : absence d'authentification

Test : POST /api/notes sans en-tête Authorization et sans jeton JWT.

Résultat observé : HTTP 201 Created.
Une nouvelle note a été créée avec l'identifiant 7.

Conclusion : L'API Spring Boot accepte actuellement la création d'une note sans authentification.

### Améliorations nécessaires

- Ajouter une authentification, par exemple avec Spring Security et JWT.
- Contrôler les autorisations selon les rôles étudiant, enseignant et administrateur.
- Empêcher un étudiant d'accéder aux notes d'un autre étudiant.
- Restreindre la création, la correction et la suppression des notes aux utilisateurs autorisés.

Conclusion générale : Spring Boot facilite la validation, l'accès aux données et la gestion des erreurs, mais ne remplace pas la mise en place explicite de l'authentification et des autorisations.
