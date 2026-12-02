# R5.A.08 - Qualité de développement
# TP4 - Architecture orientée événements avec Kafka

Théodose GOURDAIN et Clovis SANCEO 3A2


# Partie 1 - La vidéo
## Exercice 1 - Réponses aux questions

### Question 1
L'architecture hexagonale cherche à résoudre le problème du couplage. En effet, sur de vielles architectures supposées séparer la logique métier du contrôleur ou encore de la persistance, au final, on se retrouve avec un peu de chaque partie dans tous les composants. En cas de modification de la base de données, on est obligé de toucher à l'ensemble de l'application plutôt que simplement au changement de la persistence.

Par exemple, si, dans un contrôleur, on définit les colonnes de la base de données avec des annotations Hibernate et les réponses REST avec des annotations Jackson, on se retrouve avec les 3 éléments (logique métier, persistance, contrôleur) au même endroit. Ainsi, à la moindre modification, c'est toute l'application qui plante (réaction en chaîne).

On cherche donc une solution qui permettrait de séparer proprement nos 3 éléments.

### Question 2

Le **domaine** représente la logique métier. Il implémente les fonctionnalités de l'application et ne dépend ni du contrôleur ni de la persistence. Au contraire, c'est eux qui doivent s'adapter à sa structure pour lui donner les bonnes informations.

Un **port** est une interface qui permet de communiquer les informations au domaine. Les informations doivent respecter la nomenclature imposée par le domaine.

Un **adaptateur** est ce qui permet à un composant externe au domaine d'adapter ses données pour les transmettre dans le bon format au domaine.

### Question 3

On a deux sortes de port : les ports primaires (**API**) qui ont besoin du domaine pour fonctionner (page web par exemple) et les ports secondaires (**SPI**) qui permettent d'envoyer les données au domaine.

Pour les deux ports, l'interface est définit et implémenté par le domaine, c'est lui qui pose les règles. Ce sont ensuite les ports qui appelle cette interface pour envoyer les informations.

### Question 4

Ce sont les adaptateurs qui dépendent du domaine. Le domaine est conçu pour implémenter la logique métier uniquement, on lui envoie les données ou on lui demande des informations, il ne doit pas dépendre d'autres instances.

Cela met donc en oeuvre le principe de l'inversion des dépendances (D de SOLID). Le domaine met en place des interfaces pour que l'extérieur puisse communiquer avec lui, pas les implémentations directes.

### Question 5

Dans ce type d'architecture, on teste les différentes parties à part avec des stubs. Ces tests sont rapides et stables car il n'y a pas de communication avec les autres parties, les données qui devraient être transmises sont écrites en dur.

### Question 6

Dans ce TP, nous allons mettre en place des interfaces abstraites pour que les éléments extérieurs communiquent avec notre logique métier. De cette manière, notre logique métier ne dépendra plus des outils comme Kafka ou Redis. Parallèlement à cela, nous devrons mettre en place des adaptateurs pour que la transition se passe correctement. Enfin, nous allons mettre en place des tests avec des stubs.

Cette architecture hexagonale a cependant une limite. En effet, si l'on modifie la logique métier, on est obligé de modifier tous les adaptateurs qui en dépendent. Quand il y en a de plus en plus, avec une certaine complexité d'application, cela peut s'avérer contraignant en cas de mise à jour.

Cette architecture peut également être coûteuse, si l'on doit compter un service pour chaque adaptateur en plus du domaine.

# Partie 2 : Choix du microservice et diagnostic

### Question 1

![Structure de MS-ProximityDetection](ms-proximity-detection/structure.png)

### Question 2

On liste les imports dans nos classes Java pour déterminer si certains sont problématiques, en rapport avec la logique métier. On utilise la commande fournie par le sujet.

Spring Boot et Kafka sont importés dans les classes `MsProximityDetectionApplication`, `LocationEventListener` et `KafkaViolationEventPublisher`, ce qui est normal considérant le rôle de ces classes.

Cependant, nous avons besoin de Spring (une annotation) dans la classe `ProximityDetectionService` qui fait partie de notre logique métier. Par ailleurs, `ProximityRulesService` importe `StringRedisTemplate`. Ce dernier import est problématique, car les règles métiers et l'accès à Redis se retrouvent mélangés dans une seule et même classe.

### Question 3

| Règle métier | Localisation | Démarrage d'un service tiers nécessaire |
| :------- | :------- | :------- |
| Une violation existe si la distance est strictement inférieure au seuil | `detection.ProximityDetectionService (checkRule)` | Redis |
| On ne vérifie pas une règle si la position de l'autre utilisateur est inconnue | `detection.ProximityDetectionService (checkRule)` | Redis |
| Une règle sans seuil est ignorée | `rules.ProximityRulesService` et `detection.ProximityDetectionService` | Redis |
| Un seuil non numérique est ignoré | `rules.ProximityRulesService (getThreshold)` | Redis |
| Un utilisateur sans règle n'a rien à vérifier (ensemble vide) | `rules.ProximityRulesService (getRestrictedUsers)` | Redis |
| On ignore une position plus ancienne que la dernière connue (ou de même instant, donc un doublon) | `detection.PositionStore (updateIfNewer)` | Non |
| Calcul de la distance | `detection.DistanceCalculator (distanceInMeters)` | Non |
| Un événement sans `userId` ou sans `timestamp` valide est rejeté | `event.LocationUpdatedEvent (toPosition)` | Non |