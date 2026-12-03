package r5a08.finduser.ms_proximity_detection.adapters.out.redis;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;
import r5a08.finduser.ms_proximity_detection.domain.port.out.PositionStore;

/**
 * Adaptateur secondaire (Partie 6) : dernières positions connues stockées dans Redis.
 * Contrairement à InMemoryPositionStore, les positions survivent au redémarrage du service.
 *
 * Une position par utilisateur, dans un hash Redis :
 *   position:last:{userId}  →  latitude, longitude, timestamp (ISO 8601, UTC)
 *
 * Activé par défaut ; app.position-store=memory revient au stockage en mémoire.
 */
@Component
@ConditionalOnProperty(name = "app.position-store", havingValue = "redis", matchIfMissing = true)
public class RedisPositionStore implements PositionStore {

    private static final Logger log = LoggerFactory.getLogger(RedisPositionStore.class);

    private static final String KEY_PREFIX = "position:last:";

    private final StringRedisTemplate redis;

    public RedisPositionStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void save(Position position) {
        // Les trois champs sont écrits en une seule commande (HSET) : jamais de position à moitié enregistrée
        redis.opsForHash().putAll(KEY_PREFIX + position.userId(), Map.of(
                "latitude", Double.toString(position.latitude()),
                "longitude", Double.toString(position.longitude()),
                "timestamp", position.timestamp().toString()));
    }

    @Override
    public Optional<Position> lastKnown(String userId) {
        Map<Object, Object> fields = redis.opsForHash().entries(KEY_PREFIX + userId);
        if (fields.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new Position(
                    userId,
                    Double.parseDouble((String) fields.get("latitude")),
                    Double.parseDouble((String) fields.get("longitude")),
                    Instant.parse((String) fields.get("timestamp"))));
        } catch (RuntimeException ex) {
            // Donnée corrompue ou incomplète : traitée comme une position inconnue
            log.warn("Position illisible dans Redis pour l'utilisateur {} : {} ({})", userId, fields, ex.getMessage());
            return Optional.empty();
        }
    }
}