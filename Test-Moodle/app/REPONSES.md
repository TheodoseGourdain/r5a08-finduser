# TP5 — Contrôle d’accès avec Keycloak et Spring Security

Compte rendu limité aux parties 1 à 4. Les secrets, mots de passe et jetons ne figurent pas dans ce document.

## Partie 1 — L’application fournie

### Exercice 1

Quatre actions possibles sans authentification dans l’application initiale :

1. Lire la liste des utilisateurs (`GET /api/users`).
2. Lire les positions de tous les utilisateurs ou d’un utilisateur particulier (`GET /api/locations`).
3. Créer une position en indiquant le nom d’un autre utilisateur (`POST /api/locations`).
4. Supprimer un utilisateur (`DELETE /api/users/{id}`).

Deux démonstrations effectuées **avant** de sécuriser la gateway :

```bash
curl -i http://localhost:8080/api/users
curl -i 'http://localhost:8080/api/locations?username=bob'
curl -i -X POST http://localhost:8080/api/locations \
  -H 'Content-Type: application/json' \
  -d '{"latitude":47.66,"longitude":-2.76,"username":"bob"}'
```

Codes observés : `GET /api/users` → **200**, `GET /api/locations?username=bob` → **200**. La requête du README `POST /api/locations` avec `{"latitude":47.66,"longitude":-2.76,"username":"bob"}` a répondu **201** sans jeton.

Les autres opérations du README ont également été vérifiées après sécurisation, avec un jeton : `GET /api/locations` → **200** et `DELETE /api/users/{id}` → **204** pour un utilisateur temporaire créé à cet effet par Alice, puis supprimé. L’utilisateur initial `charlie` (identifiant 3) est présent dans la base.

Le fichier `.env` est ignoré par Git pour ne pas exposer les mots de passe de développement dans le dépôt et son historique. On remettrait les secrets à un nouveau membre par un canal sécurisé (par exemple un coffre de mots de passe d’équipe), séparément du code.

## Partie 2 — Configurer Keycloak

### Exercice 2

Realm `ms-user-location`, rôles de realm `user` et `admin`, comptes `alice` (`user`, `admin`), `bob` (`user`) et `charlie` (`user`). Client confidentiel OpenID Connect `tp5-client`, flux Standard et Direct access grants activés, URI de redirection `https://oauth.pstmn.io/v1/callback`.

### Exercice 3

Demande de jeton pour Bob (`SECRET` désigne le secret du client, à fournir localement sans le commiter) :

```bash
curl -i -s -X POST \
  'http://localhost:8180/realms/ms-user-location/protocol/openid-connect/token' \
  -d grant_type=password -d client_id=tp5-client \
  --data-urlencode "client_secret=$SECRET" \
  -d username=bob -d password=bob
```

Code observé : **200**. `iss` est l’adresse du realm qui a émis le JWT (`http://localhost:8180/realms/ms-user-location`) ; `sub` est l’identifiant unique du compte Keycloak ; `preferred_username` vaut `bob` ; `realm_access.roles` contient notamment `user` (ainsi que des rôles par défaut de Keycloak). La durée observée est `exp - iat = 300` secondes, soit **5 minutes**. Le corps du JWT peut être lu sans clé parce qu’il est encodé en Base64URL, **pas chiffré** ; la signature et les clés publiques permettent de vérifier son authenticité.

Métadonnées OpenID Connect :

```bash
curl -s 'http://localhost:8180/realms/ms-user-location/.well-known/openid-configuration' \
  | jq '{token_endpoint, jwks_uri}'
```

Code observé : **200** ; `token_endpoint` vaut `http://localhost:8180/realms/ms-user-location/protocol/openid-connect/token` et `jwks_uri` vaut `http://localhost:8180/realms/ms-user-location/protocol/openid-connect/certs`.

L’émetteur public du JWT est `localhost:8180` ; les conteneurs récupèrent les clés via `keycloak:8080`.

## Partie 3 — Protéger la gateway

### Exercice 4

Pour reproduire les tests, relever le secret du client dans la console Keycloak et préparer deux jetons. Ne pas enregistrer les jetons ou le secret dans le dépôt :

```bash
read -rs -p 'Secret tp5-client : ' SECRET
printf '\n'
BOB_TOKEN=$(curl -s -X POST \
  'http://localhost:8180/realms/ms-user-location/protocol/openid-connect/token' \
  -d grant_type=password -d client_id=tp5-client \
  --data-urlencode "client_secret=$SECRET" \
  -d username=bob -d password=bob | jq -r .access_token)
ALICE_TOKEN=$(curl -s -X POST \
  'http://localhost:8180/realms/ms-user-location/protocol/openid-connect/token' \
  -d grant_type=password -d client_id=tp5-client \
  --data-urlencode "client_secret=$SECRET" \
  -d username=alice -d password=alice | jq -r .access_token)
```

Après reconstruction de la gateway, tester (`JETON_MODIFIE` est un jeton dont on a changé un caractère de la signature ; `JETON_EXPIRE` est un jeton ayant dépassé sa durée de validité) :

```bash
curl -i http://localhost:8080/api/users
curl -i -H "Authorization: Bearer $BOB_TOKEN" http://localhost:8080/api/users
curl -i -H "Authorization: Bearer $JETON_MODIFIE" http://localhost:8080/api/users
curl -i -H "Authorization: Bearer $JETON_EXPIRE" http://localhost:8080/api/users
```

Codes observés : respectivement **401**, **200**, **401**, **401**. Pour le dernier cas, la durée de vie du jeton a été temporairement ramenée à une seconde dans le realm ; après son expiration (et la tolérance d’horloge du serveur), la durée initiale de **300 secondes** a été rétablie. La requête `curl -i http://localhost:8080/actuator/health` répond **200** sans jeton. L’en-tête `Authorization` est transmis aux microservices pour qu’ils puissent valider le même jeton et appliquer leurs propres règles d’accès.

## Partie 4 — Défense en profondeur dans user-service

### Exercice 5

Test direct avant puis après sécurisation du service :

```bash
docker compose exec gateway curl -si http://user-service:8080/api/users
```

Codes observés : **200 avant** sécurisation de `user-service`, puis **401 après**.

Tests à effectuer via la gateway avec des jetons valides :

```bash
curl -i http://localhost:8080/api/users
curl -i -H "Authorization: Bearer $BOB_TOKEN" http://localhost:8080/api/users
curl -i -X POST -H "Authorization: Bearer $BOB_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"username":"test-bob","name":"Test Bob","email":"test-bob@example.org"}' \
  http://localhost:8080/api/users
curl -i -X DELETE -H "Authorization: Bearer $BOB_TOKEN" \
  http://localhost:8080/api/users/3
curl -i -X POST -H "Authorization: Bearer $ALICE_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"username":"test-alice","name":"Test Alice","email":"test-alice@example.org"}' \
  http://localhost:8080/api/users
```

Codes observés, dans l’ordre : **401**, **200**, **403**, **403**, **201**. L’appel direct sans jeton répond **401** après sécurisation.

`401` signifie qu’il manque une authentification valide (jeton absent, invalide ou expiré). `403` signifie ici que le jeton est valide mais que les droits sont insuffisants. La règle finale `denyAll()` refuse les routes qui n’ont pas été explicitement autorisées, même à un utilisateur authentifié ; `authenticated()` laisserait passer toutes ces routes.

Vérifications complémentaires directement depuis la gateway : `GET /api/users/2` avec le jeton Bob → **200**, `GET /api/other` avec le jeton Bob → **403**, `GET /actuator/health` sans jeton → **200**.

## Partie 5 — Autorisation par ressource dans location-service

### Exercice 6

`location-service` valide lui-même le JWT et exige le rôle `user` sur `/api/locations/**`. Le nom de l'utilisateur provient du claim `preferred_username` du jeton, pas du paramètre `username` ni du corps JSON. Un utilisateur ordinaire ne voit que ses propres positions ; le rôle `admin` peut consulter toutes les positions ou les filtrer par `?username=...`, et accéder aux positions des autres par identifiant.

Avec `$BOB_TOKEN` et `$ALICE_TOKEN` obtenus comme en partie 3 :

```bash
curl -i http://localhost:8080/api/locations
curl -i -H "Authorization: Bearer $BOB_TOKEN" \
  'http://localhost:8080/api/locations?username=alice'
curl -i -H "Authorization: Bearer $BOB_TOKEN" \
  http://localhost:8080/api/locations/1
curl -i -X DELETE -H "Authorization: Bearer $BOB_TOKEN" \
  http://localhost:8080/api/locations/1
curl -i -X POST -H "Authorization: Bearer $BOB_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"latitude":47.66,"longitude":-2.76,"username":"alice"}' \
  http://localhost:8080/api/locations
curl -i -H "Authorization: Bearer $ALICE_TOKEN" \
  http://localhost:8080/api/locations
```

Codes observés, dans l'ordre : **401**, **200** (uniquement les positions de Bob, malgré `username=alice`), **403**, **403**, **201** (réponse avec `username` égal à `bob`), **200** (les quatre positions initiales). Bob reçoit aussi **404** pour un identifiant inexistant ; Alice reçoit **200** en consultant la position 3 de Bob et **204** en supprimant la position temporaire créée pendant le test. Les positions initiales ont été conservées.

Faire confiance à `username` fourni par le client permettrait de consulter ou d'enregistrer des positions au nom d'autrui en modifiant simplement la requête. L'identité doit provenir du jeton vérifié, et les autorisations doivent être contrôlées pour chaque ressource : sinon il s'agit d'un **Broken Access Control** (OWASP).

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
