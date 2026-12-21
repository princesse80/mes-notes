REPONSES-B — Partie B : La décision

Question 1 — Requête HTTP et réponse

Écrivez la requête HTTP envoyée pour accepter la réclamation 1 avec la note 11, puis la réponse.

La page envoie une requête HTTP PUT vers l’API pour accepter la réclamation et modifier la note.

Requête HTTP :

PUT /api/decisions/1 HTTP/1.1
Host: localhost:8080
Content-Type: application/json
{
  "statut": "acceptee",
  "reponse": "Exercice 3 recompté.",
  "nouvelleValeur": 11
}

Réponse attendue :

HTTP/1.1 200 OK
Content-Type: application/json;charset=UTF-8
{
  "id": 1,
  "statut": "acceptee",
  "reponse": "Exercice 3 recompté.",
  "noteId": 2,
  "valeurNote": 11
}

Le serveur accepte la réclamation et modifie la note de 9/20 à 11/20.

Question 2 — PUT et idempotence

Pourquoi PUT ? La seconde décision donne 409 : la route est-elle encore idempotente ?

Nous utilisons PUT pour modifier l’état d’une réclamation existante.

Une opération est idempotente si sa répétition ne change pas davantage l’état du serveur.

La première requête modifie la réclamation. La deuxième retourne 409 Conflict, car la réclamation est déjà traitée.

La route reste idempotente du point de vue de l’état des données : la deuxième requête ne provoque aucune nouvelle modification, même si le code HTTP est différent.

Question 3 — Transactions, concurrence et jointures

Que pourrait-il arriver sans transaction ?

Sans transaction, la réclamation pourrait être acceptée sans que la note soit modifiée, ou inversement.

La transaction garantit que les deux modifications sont effectuées ensemble.

* setAutoCommit(false) : désactive la validation automatique.
* commit() : valide toutes les modifications.
* rollback() : annule les modifications en cas d’erreur.

Et si deux enseignants décidaient au même instant ?

Les deux enseignants pourraient essayer de traiter la même réclamation.

Nous utilisons SELECT ... FOR UPDATE dans une transaction pour verrouiller la ligne concernée et empêcher deux décisions simultanées.

La première décision est enregistrée. La seconde doit être refusée avec le code 409.

Pourquoi une seule requête avec des jointures ?

Les jointures (JOIN) permettent de récupérer les réclamations, les notes et les matières en une seule requête SQL.

Cela évite plusieurs requêtes inutiles et améliore les performances.

Question 4 — Sécurité XSS

Pour la réclamation piégée, qui est la victime ?

La victime est l’enseignant qui consulte la réclamation dans son navigateur.

Que pourrait faire l’auteur si la page utilisait innerHTML ?

Le code malveillant contenu dans le motif pourrait être exécuté dans le navigateur de l’enseignant.

Il pourrait modifier la page ou tenter de récupérer des informations accessibles au JavaScript.

Pour éviter cette attaque XSS, nous utilisons textContent au lieu de innerHTML.

Ainsi, les données non fiables sont affichées comme du texte et non comme du code HTML exécutable.

Question 5 — Notification en temps réel

L’étudiant veut être prévenu dès qu’une décision est prise. Polling, SSE ou WebSocket ?

Nous pouvons utiliser SSE (Server-Sent Events).

Avec SSE, le serveur envoie directement une notification au navigateur de l’étudiant lorsqu’un enseignant prend une décision.

Le polling oblige le navigateur à interroger régulièrement le serveur.

WebSocket permet une communication bidirectionnelle, mais cette fonctionnalité n’est pas nécessaire ici.

SSE est donc adapté, car les notifications vont principalement du serveur vers l’étudiant.

Où faut-il choisir à qui envoyer chaque événement ?

Le filtrage doit être effectué côté serveur, dans l’API.

Le serveur doit envoyer chaque décision uniquement à l’étudiant concerné, afin de protéger la confidentialité des données.
