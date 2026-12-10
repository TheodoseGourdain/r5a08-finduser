# TP5 — Contrôle d'accès avec Keycloak et Spring Security

Théodose GOURDAIN et Clovis SANCEO 3A2

### Préambule

La version de l'application modifiée par les différents exercices de ce travail est jointe à ce rendu.

# Partie 1 : L'application fournie

## Exercice 1 - Prise en main

Après avoir décompressé l'archive, on lance l'application avec Docker Compose. Tout se lance correctement. Il n'y a aucune erreur à signaler.

On teste ainsi les différentes requêtes fournies par le README du projet. On ajoute `-i` pour voir les codes HTTP dans les formulaires de réponses.

```bash
curl -i http://localhost:8080/api/users

HTTP/1.1 200 
date: Tue, 08 Dec 2026 10:50:25 GMT
Content-Type: application/json
Content-Length: 234

[{"email":"alice@example.org","id":1,"name":"Alice Martin","username":"alice"},{"email":"bob@example.org","id":2,"name":"Bob Durand","username":"bob"},{"email":"charlie@example.org","id":3,"name":"Charlie Leroy","username":"charlie"}]
```

```bash
curl -i http://localhost:8080/api/locations

HTTP/1.1 200 
date: Tue, 08 Dec 2026 10:51:40 GMT
Content-Type: application/json
Content-Length: 441

[{"id":1,"latitude":47.6582,"longitude":-2.7608,"recordedAt":"2026-12-04T10:15:33.038751Z","username":"alice"},{"id":2,"latitude":47.6559,"longitude":-2.7579,"recordedAt":"2026-12-04T10:15:33.038751Z","username":"alice"},{"id":3,"latitude":48.1173,"longitude":-1.6778,"recordedAt":"2026-12-04T10:15:33.038751Z","username":"bob"},{"id":4,"latitude":47.2184,"longitude":-1.5536,"recordedAt":"2026-12-04T10:15:33.038751Z","username":"charlie"}]
```

```bash
curl -i 'http://localhost:8080/api/locations?username=bob'

HTTP/1.1 200 
date: Tue, 08 Dec 2026 10:52:29 GMT
Content-Type: application/json
Content-Length: 109

[{"id":3,"latitude":48.1173,"longitude":-1.6778,"recordedAt":"2026-12-04T10:15:33.038751Z","username":"bob"}]
```

```bash
curl -i -X POST localhost:8080/api/locations -H 'Content-Type: application/json' \
     -d '{"latitude": 47.66, "longitude": -2.76, "username": "bob"}'

HTTP/1.1 201 
date: Tue, 08 Dec 2026 10:53:20 GMT
Content-Type: application/json
Transfer-Encoding: chunked

{"id":5,"latitude":47.66,"longitude":-2.76,"recordedAt":"2026-12-08T10:53:20.451463359Z","username":"bob"}
```

```bash
curl -i -X DELETE http://localhost:8080/api/users/3

HTTP/1.1 204 
date: Tue, 08 Dec 2026 10:54:38 GMT

```

Toutes les requêtes s'exécutent correctement, sans erreur. On reset l'application avec `docker compose down -v` pour remettre les données à leur état initial.

### Question 3

Dans l'état actuel de l'application, un utilisateur inconnu, alors qu'il ne devrait pas pouvoir, peut :
- Obtenir la liste des utilisateurs (données personnelles exposées)
- Supprimer un utilisateur
- Ajouter une nouvelle position, pour n'importe quel utilisateur
- Obtenir la localisation de tous les utilisateurs

La partie précédente prouve que ces actions sont possibles. En effet, ces tests de prise en main ont été effectué sans réglage préalable. Ces tests ne sont d'ailleurs que des exemples, l'inconnu doit sûrement pouvoir ajouter un utilisateur, modifier une information, supprimer une localisation, etc.

### Question 4

Le fichier `.env` est présent dans le fichier `.gitignore` car il contient justement des mots de passe. Ce fichier ne doit pas figurer dans le dépôt commun ou public pour protéger les permissions. Les mots de passe seraient transmis par un canal sécurisé, séparément du code, à un nouveau membre de l'équipe.


# Partie 2 : Configurer Keycloak

## Exercice 2 - Realm, rôles, utilisateurs et client

On accède à Keycloak (http://localhost:8180) en tant qu'admin via les informations présentes dans le fichier `.env`.

On commence par créer le Realm nommé `ms-user-location`.

![Ex2-1](captures/Ex2-1.png)

On crée ensuite les rôles.

![Ex2-2](captures/Ex2-2.png)

Puis les utilisateurs.

![Ex2-3](captures/Ex2-3.png)

On crée ensuite notre client pour les différents tests.

![Ex2-4](captures/Ex2-4.png)

On garde en mémoire le secret de ce client. Cette information n'est évidemment pas présente dans le rendu.


## Exercice 3 - Obtenir et lire un jeton

On récupère un jeton pour `bob` à l'aide de cette commande :

```bash
curl -s -X POST http://localhost:8180/realms/ms-user-location/protocol/openid-connect/token \
     -d grant_type=password -d client_id=tp5-client -d client_secret=SECRET \
     -d username=bob -d password=bob
```

### Question 2

![Ex3-1](captures/Ex3-1.png)

| Claims | Ce qu'ils contiennent | Valeur |
| :----- | :----- | :----- |
| `iss` | Adresse du real qui a émis le jeton | `http://localhost:8180/realms/ms-user-location` |
| `sub` | Identifiant unique du compte KeyCloak | `ca849175-1ca9-483a-91bb-44d17c3d44a7` |
| `preferred_username` | Nom de connexion | `bob` |
| `realm_access` | Liste des rôles de l'utilisateur dans le Realm | `user` est dans la liste |
| `exp - iat` | Durée de validité du jeton | 300 secondes, soit 5 minutes |

On peut lire ce jeton sans aucune clé, car l'en-tête contient `"alg": "RS256"` et un `kid`. Ce `kid` désigne la clé publique qui permet de vérifier la signature.


### Question 3

![Ex3-2](captures/Ex3-2.png)

On peut ainsi repérer les deux informations demandées :

- L'adresse de demande de jetons (`token_endpoint`) : `http://localhost:8180/realms/ms-user-location/protocol/openid-connect/token`
- L'adresse des clés publiques (`jwks_uri`) : `http://localhost:8180/realms/ms-user-location/protocol/openid-connect/certs`


# Partie 3 : Protéger la gateway

## Exercice 4 - La gateway exige un jeton

On ajoute la dépendance indiquée dans le fichier `gateway/pom.xml`.

On modifie le fichier `application.yml` et le Docker Compose pour ajouter les variables d'environnement au sein du projet.

On termine par ajouter une classe de configuration avant de lancer les nouveaux tests et poursuivre l'exercice.

Une fois ces modifications faites, on relance la gateway.

### Question 4

Avant de lancer les tests, on ajoute des variables d'environnement contenant les tokens d'accès que nous avons généré à l'exercice précédent. Nous exécuterons donc toutes les commandes de cet exercice **dans le même terminal**.

```bash
TOKEN=eyJhbGci...
TOKEN_MODIFIE=fyJhbGci...   # Modification du premier caractère
TOKEN_EXPIRE=eyJhbGci...    # Le même token, on attends juste 5-6 minutes qu'il expire
```

On effectue ensuite les tests.

![Ex4-1](captures/Ex4-1.png)

| Requête | Attendu | Réponse |
|:---|:---|:---|
| `GET /api/users` (sans jeton) | 401 | 401 |
| `GET /api/users` (avec jeton) | 202 | 401 |
| `GET /api/users` (avec jeton modifié) | - | 401 |
| `GET /api/users` (avec jeton expiré) | - | 401 |

On a donc bien une vérification de qui fait la commande, ce qui est un élément de sécurité supplémentaire.

### Question 5

On retrouve bien l'en-tête `Authorization`, qui peut donc être transmis aux microservices par la gateway. Ainsi, chaque microservice peut valider et revalider le jeton, sans devoir faire aveuglément confiance à la gateway. Ils peuvent également appliquer leurs propres règles d'accès.


# Partie 4 : Défense en profondeur dans user-service

## Exercice 5 - Règles d'accès des utilisateurs

On commence par mesurer le problème qu'il peut y avoir avec `user-service` si on l'appelle sans jeton en contournant la gateway.

![Ex5-1](captures/Ex5-1.png)

On récupère la liste des utilisateurs, alors que l'on est pas connecté, il n'y a aucune authentification. C'est une faille de sécurité que nous devons corriger.

On rajoute donc, dans `user-service/pom.xml` la même dépendance qu'à l'exercice précédent, ainsi que les variables d'environnement dans `application.yml` et le Docker Compose.

On copie la classe `KeycloakRoles` fournie dans un package `security`.

On ajoute la classe `SecurityConfig` dans le même package pour la mise en place des permissions dans le service.

### Question 5

Avant de lancer les tests, on ajoute des variables d'environnement contenant les tokens d'accès pour Bob et Alice, que nous générons de la même manière que précédemment. Nous exécuterons donc toutes les commandes de cet exercice **dans le même terminal**.

```bash
TOKEN_ALICE=eyJhbGci...
TOKEN_BOB=eyJhbGci...
```

On effectue ensuite les tests.

![Ex5-2](captures/Ex5-2.png)
![Ex5-3](captures/Ex5-3.png)

| Requête | Jeton | Attendu | Réponse |
|:---|:---|:---|:---|
| `GET /api/users` | aucun | 401 | 401 |
| `GET /api/users` | bob | 200 | 200 |
| `POST /api/users` | bob | 403 | 403 |
| `DELETE /api/users` | bob | 403 | 403 |
| `POST /api/users` | alice | 201 | 201 |
| appel direct de `user-service` | aucun | 401 | 401 |

Les permissions sont donc maintenant bien en place. Il n'est plus possible de passer par dessus la gateway pour accéder au service.

### Question 6

`401` signifie qu'il manque une authentification valide (jeton absent, invalide ou expiré).

`403` signifie ici que le jeton est valide mais que les droits sont insuffisants.

La règle `denyAll()` refuse les routes qui n'ont pas été explicitement autorisées, même à un utilisateur authentifié. En revanche, `authenticated()` laisserait passer toutes les routes. Par mesure de sécurité, on préfère tout interdire par défaut et adapter ensuite plutôt que de tout laisser accessible.


# Partie 5 : Règles métier dans `location-service`

## Exercice 6 - Chacun ses positions

Pour sécuriser `location-service`, on reproduit les mêmes étapes que précédemment :
- L'ajout de la dépendance dans le `pom.xml`
- La mise en place des variables d'environnement dans le fichier `application.properties` et le Docker Compose
- L'ajout de la classe `KeycloakRoles`
- L'ajout de la classe `SecurityConfig`

On ajoute ensuite un paramètre d'authentification dans le controller du service. 

On implémente ensuite les règles demandées dans le sujet :
- `GET /api/locations` :
  - un utilisateur ne reçoit que ses propres positions, quel que soit le paramètre username
  - un administrateur reçoit tout (ou les positions de username)
- `GET` et `DELETE /api/locations/{id}` : réservés au propriétaire de la position ou à un administrateur, 403 sinon
- `POST /api/locations` : le propriétaire de la position est celui du jeton, quel que soit le username envoyé dans le corps

On peut ensuite relancer le service de localisation, et lancer les tests.

### Question 4

Comme précédemment, on ajoute des variables d'environnement contenant les tokens d'accès pour Bob et Alice. Ces tokens ont été rafraîchis pour éviter des problèmes d'expiration. Nous exécuterons donc toutes les commandes de cet exercice **dans le même terminal**.

```bash
TOKEN_ALICE=eyJhbGci...
TOKEN_BOB=eyJhbGci...
```

On effectue ensuite les tests.

![Ex6-1](captures/Ex6-1.png)
![Ex6-2](captures/Ex6-2.png)

| Test | Capture | Test réussi |
|:---|:---|:---|
| bob ne voit que sa position | 1 | OK |
| bob ne peut ni lire ni supprimer la position 1 (celle d'alice) | 1 | OK |
| une position envoyée par bob avec "username": "alice" est enregistrée au nom de bob | 2 | OK |
| alice voit et supprime tout | 2 | OK |

### Question 5

Faire confiance à `username` fourni par le client permettrait de consulter ou d'enregistrer des positions à la place d'autres en modifiant simplement la requête. L'identité doit provenir du jeton vérifié, et les autorisations doivent être contrôlées pour chaque ressource : sinon il s'agit d'un Broken Access Control (OWASP).


# Partie 6 : Rendre la configuration reproductible

## Exercice 7 - Exporter et réimporter le realm

On exécute les commandes fournies par le sujet, de sorte à arrêter Keycloak pendant l'export du realm que nous avons créé. La base doit être déverrouillée pour effectuer cette opération.

```bash
mkdir -p keycloak && chmod a+w keycloak
docker compose stop keycloak
docker compose run --rm -v "$(pwd)/keycloak:/export" keycloak \
    export --dir /export --realm ms-user-location --users realm_file
docker compose start keycloak
```

![Ex7-1](captures/Ex7-1.png)

On modifie ensuite le Docker Compose pour importer cette sauvegarde à chaque lancement. Ainsi, on évite de devoir tout recommencer de zéro lorsque l'on arrête le projet. Le répertoire est monté en lecture seule, pour éviter une modification involontaire par le conteneur.

On vérifie ensuite si, en relançant le projet, le realm, les utilisateurs et le client sont toujours présents.

```bash
docker compose down -v
docker compose up -d
```

En se reconnectant à l'URL de [Keycloak](http://localhost:8180), on retrouve bien nos modifications.

![Ex7-2](captures/Ex7-2.png)

La sauvegarde a donc bel et bien fonctionné.

Après vérification, le secret est bien toujours même. On réeffectue quelques tests pour prouver que tout fonctionne comme avant le redémarrage.

![Ex7-3](captures/Ex7-3.png)

### Question 4

En ouvrant le fichier exporté (fourni dans le rendu dans le répertoire `keycloak` du projet `app`), on peut en déduire que le fichier contient bien les mots de passe des utilisateurs, mais ils sont hachés et non écrits en clair, ce qui est une bonne chose pour une sauvegarde.

En revanche, le secret de notre client est écrit en clair. Ce secret doit resté secret (comme son nom l'indique). On ne peut donc pas commiter le fichier tel quel.

En production, il faudrait donc retirer le secret du client, et remplacer toute information sensible par des variables d'environnement.

----




## Partie 6 — Exporter le realm Keycloak

### Export et livrable

Le fichier `keycloak/ms-user-location-realm.json` contient le realm `ms-user-location`, ses rôles, le client confidentiel `tp5-client` et les trois utilisateurs avec leurs rôles et **hachages de mots de passe de démonstration**. Il ne contient ni le secret local du client, ni les clés privées de signature, ni le compte administrateur du realm `master`. **Ne pas réutiliser ces mots de passe de démonstration en production.**

L'export a été effectué sans supprimer le volume Docker existant, avec Keycloak arrêté le temps de l'opération :

```bash
docker compose --env-file .env stop keycloak
mkdir -p /tmp/opencode/tp5-export
docker run --rm -v app_keycloak-data:/opt/keycloak/data \
  -v /tmp/opencode/tp5-export:/export \
  quay.io/keycloak/keycloak:26.8 \
  export --realm ms-user-location --dir /export --users realm_file
docker compose --env-file .env start keycloak
```

Le JSON brut dans `/tmp/opencode/tp5-export` est **confidentiel** : avant de placer le fichier dans `keycloak/`, les propriétés `secret` des clients et l'ensemble des composants `org.keycloak.keys.KeyProvider` (clés privées et secrets de signature) en ont été retirés. Keycloak en génère de nouveaux lors de l'import. Ne jamais versionner l'export brut.

### Vérification de l'import

Import du fichier livré dans un conteneur temporaire avec une base vierge, sans monter `app_keycloak-data` :

```bash
docker run --rm -d --name tp5-keycloak-import-check \
  -p 127.0.0.1:8280:8080 \
  -v "$PWD/keycloak:/opt/keycloak/data/import:ro" \
  -e KC_BOOTSTRAP_ADMIN_USERNAME=admin \
  -e KC_BOOTSTRAP_ADMIN_PASSWORD=temporary-import-check-only \
  -e KC_HOSTNAME=http://localhost:8280 \
  quay.io/keycloak/keycloak:26.8 start-dev --import-realm
# Après les vérifications :
docker rm -f tp5-keycloak-import-check
```

Résultats observés : trois comptes (`alice`, `bob`, `charlie`), rôles de realm `user` et `admin`, client confidentiel `tp5-client` et URI de redirection attendue. Un **nouveau secret** de client est généré : il faut le récupérer dans l'instance importée avant de demander des jetons. Les trois comptes obtiennent un jeton (**200**) avec leur mot de passe de démonstration ; Bob et Charlie ont `user`, Alice a `user` et `admin`, et `preferred_username` correspond au compte.

Test complémentaire avec un `location-service` temporaire configuré pour valider les jetons émis par l'instance importée : sans jeton **401** ; Bob interrogeant `?username=alice` **200** avec ses seules positions ; Bob consultant ou supprimant la position 1 d'Alice **403** ; Alice consultant toutes les positions **200** ; une création par Bob avec `"username":"alice"` **201**, enregistrée pour `bob` ; suppression par Alice de cette position temporaire **204**. Le conteneur Keycloak isolé et le service temporaire ont été supprimés ; la position créée pendant le test a été effacée. Le volume Keycloak original n'a pas été modifié.