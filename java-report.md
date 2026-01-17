# Tech stack

Pour le contact discovery on utilise des messages envoyés via le protocole udp. Cela peut poser des questions de sécurité si les messages sont interceptés ou non reçus. Cependant comme on envoie juste les informations nécessaires ce qui n’est pas critique et la simplicité de udp permet l’envoi rapidement de message.

Par la suite l’utilisation du protocole TCP est nécessaire, question de sécurité et de fiabilité. L’utilisateur veut être sûr d’envoyer le message à la personne qui la choisit et que ce message soit sur d’arriver.

Pour la sauvegarde des messages de conversation on a utilisé un base de données en sqllite. L’intégration à java étant très simple et fiable, cela nous a permis de rapidement et fiable pour nos conversations.

Pour l’interface, nous avons utilisé swing. La facilité d’emploi avec java fut l'élément moteur. Malgré tout, cet outil est très mal construit avec beaucoup de méthode à apprendre pour pouvoir avoir un rendu joli. Il aurait été possible d’utiliser d’autres outils si nous avions eu plus de temps.

User singleton threadsafe grâce à enum

DatabseContactList list static mais threadsafe grâce à CopyOnWriteArrayList (pas besoin de threadsafe normalement pour l’instant mais dans le futur potentiellement) 

On garde les discussions grâce à une DB SQL entre les déconnexions et les  id user sont obtenus grâce à l’adresse MAC, générer par generateUserId() dans la classe User.

IMPORTANT : pour ne pas partager les messages en étant sur une même session insa sur plusieurs ordinateurs il faut avoir un BDD SQL différente et donc dupliquer le code plusieurs fois 

User et contact n’héritent pas entre eux psq User est un singleton et pas Contact (mais les deux classes ont à peu près les mêmes méthodes / variables).

# Testing Policy

Dans le cadre de la validation de notre système, nous avons déployé une stratégie de test rigoureuse et multiniveaux. La fiabilité de la logique métier a d'abord été assurée par une suite complète de tests unitaires (JUnit), couvrant systématiquement les cas nominaux ainsi que les scénarios d'erreur critiques.
En complément de cette approche automatisée, nous avons mené des tests de comportement approfondis pour valider la cohérence globale des choix de tests. Cette phase s'est appuyée sur un débogage interactif de l'interface utilisateur : des commandes de simulation spécifiques (boutons de test) ont été intégrées temporairement pour provoquer les états du système et vérifier visuellement la conformité des réactions de l'application face aux interactions majeures.

# Highlights
code highlight : la classe User, Singleton, threadsafe et la méthode generateUserId() qui à partir de l’@ MAC créer l’id unique de l’user

La partie de code que nous aimerions mettre en avant et la classe User. Cette classe est threadsafe, puisqu’elle définit les caractéristiques de notre utilisateur. Tous les threads de notre application doivent y accéder, il était donc important de faire en sorte qu’elle ne puisse pas être modifiée au cours du temps. 
De plus, la méthode generateUserId() pousse aussi notre niveau de code plus loin en créant, à partir de l’adresse MAC de l’utilisateur, un identifiant unique. Cet identifiant est utilisé dans tout le code pour associer les messages au id et ainsi sauvegarder les conversations à l’infini.

Évidemment, pour s’assurer de la bonne exécution de notre code, il faut y associer des tests efficaces qui vérifient le plus de corner cases possibles. Les tests vérifient la stabilité de l’id, la persistence des arguments de users etc… Ces tests fut compliqués à mettre en oeuvre du à l’essence même de la classe, un singleton.


