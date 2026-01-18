# Rapport ChatSystem (UML)

## Hypothèses

-   Les utilisateurs sont sous Linux ou Windows.
-   Les utilisateurs sont sur le même réseau IP.
-   Pas de confidentialité (les utilisateurs n’ont pas besoin de s’identifier avec un mot de passe). Le profil est lié à l’adresse MAC de l'ordinateur.
-   Envoi de messages textuels uniquement.

> **Note :** Tous les diagrammes sont disponibles dans le dossier `uml` du projet disponible sur github, notamment le diagramme des classes en svg pour plus de lisibilité.

------------------------------------------------------------------------

## I) Identification des acteurs

### 1. Acteur Primaire

Il s'agit de l'entité qui initie les cas d'utilisation. Dans votre système, c'est l'opérateur humain interagissant avec l'interface graphique.

-   **Nom :** L'utilisateur (User)
-   **Rôle :** Il pilote l'application pour communiquer avec d'autres personnes.
-   **Capacités :**
    -   **Configuration de l'identité :** Il lance l'application et choisit son pseudonyme unique via la fenêtre de démarrage.
    -   **Gestion des contacts :** Il consulte la liste des utilisateurs connectés mise à jour dynamiquement par le module réseau.
    -   **Communication :** Il sélectionne un contact et initie l'envoi de messages textuels via une session de chat.
    -   **Navigation dans l'historique :** Il demande l'affichage des conversations passées.
    -   **Arrêt du système :** Il déclenche la fermeture de l'application, entraînant la notification de déconnexion au réseau.

### 2. Acteurs Secondaires

#### A. L'utilisateur distant (un Contact par rapport à l’User)

-   **Rôle :** Il reçoit les sollicitations réseau et interagit avec le protocole de communication.
-   **Interactions avec le système :**
    -   **Réponse à la découverte (UDP) :** Il reçoit les messages "Connect" broadcastés par l'acteur primaire et renvoie une réponse ("Ack" ou "Reject").
    -   **Réception de message (TCP) :** Il accepte les demandes de connexion TCP entrantes pour recevoir les messages de chat.
    -   **Signalement de présence :** Il notifie le système lorsqu'il se déconnecte ("Disconnect"), permettant la mise à jour de l'interface locale.

#### B. Le Système de Base de Données (SQLite)

-   **Rôle :** Il assure la persistance des données à travers les déconnexions et l'archivage des échanges.
-   **Interactions avec le système :**
    -   **Archivage :** Il reçoit les ordres d'insertion à chaque message envoyé ou reçu pour les sauvegarder dans le fichier `database.db`.
    -   **Restitution :** Il exécute les requêtes de sélection pour fournir l'historique complet d'une conversation lors de l'ouverture d'une fenêtre.

------------------------------------------------------------------------

## II) Diagramme use case

![](use_case.drawio.png)

------------------------------------------------------------------------

## III) Diagramme de séquence

### a) Starting

![](sequence_diagram/starting.drawio.png)

### b) Contact connecting

![](sequence_diagram/contact_connecting.drawio.png)

### c) Initiating TCP connection

![](sequence_diagram/initiating_tcp.drawio.png)

### d) Reading conversation

![](sequence_diagram/reading_conversation.drawio.png)

### e) Closing

![](sequence_diagram/closing_app.drawio.png)

------------------------------------------------------------------------

## IV) Diagramme de classes

> **Note :** \* Nous n’avons pas mis les Logger, les constantes, et les getter/setters (pour les classes `Contact`, `User`, `Message`...) de chaque classe pour ne pas alourdir les diagrammes. \* Nous n’avons pas mis non plus les classes mères classiques de Java (par exemple que `ContactNotFound extends Exception`), pour ne pas alourdir le graphique. \* Les classes `UdpSender`, `GenerateMessage` et `User` étaient beaucoup appelées par différentes classes à travers le programme. Les deux premières car possédant des méthodes statiques indispensables à l’envoi de messages sur le réseau, la dernière car contenant les informations sur l’User. Cela nous a amené à supprimer les flèches allant d’une classe quelconque vers ces 3 classes pour plus de clarté.

### 1) Vision simplifiée du projet

C’est une vision très simple, ne comportant que les classes les plus importantes.

![](class_diagram/class_diagram.drawio.png)

### 2) Diagramme de classes segmenté

#### a) Main

![](class_diagram/segmented_diagram/Main.drawio.png)

#### b) GUI

![](class_diagram/segmented_diagram/GUI.drawio.png)

#### c) Network

![](class_diagram/segmented_diagram/network.drawio.png)

#### d) Databases

![](class_diagram/segmented_diagram/databases.drawio.png)

#### e) People

![](class_diagram/segmented_diagram/people.drawio.png)

### 3) Diagramme de classes complet

## (Disponible en format SVG dans le dossier uml)

![](class_diagram/class_diagram.drawio.png)
