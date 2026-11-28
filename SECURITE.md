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


