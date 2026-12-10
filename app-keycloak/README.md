# TP5 - Application User/Location (sans sécurité)

```
            :8080                       :8180
client ---> gateway ---> user-service ---> user-db
                    \--> location-service ---> location-db
            keycloak (console d'administration)
```

## Lancer

```bash
docker compose up -d --build      # premier lancement : quelques minutes
docker compose ps
```

## Tester

```bash
curl localhost:8080/api/users
curl localhost:8080/api/locations
curl localhost:8080/api/locations?username=bob
curl -X POST localhost:8080/api/locations -H 'Content-Type: application/json' \
     -d '{"latitude": 47.66, "longitude": -2.76, "username": "bob"}'
curl -X DELETE localhost:8080/api/users/3
```

Console Keycloak : http://localhost:8180 (admin / valeur de `KC_ADMIN_PASSWORD` dans `.env`).

## Repartir de zéro

```bash
docker compose down -v            # supprime aussi les bases et le realm Keycloak
```
