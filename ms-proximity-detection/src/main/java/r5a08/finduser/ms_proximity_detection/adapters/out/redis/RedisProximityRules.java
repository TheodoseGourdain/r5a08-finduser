package r5a08.finduser.ms_proximity_detection.adapters.out.redis;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import r5a08.finduser.ms_proximity_detection.domain.model.ProximityRule;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ProximityRules;

/** Lit les règles et leurs seuils dans les clés Redis du TP3. */
@Component
public class RedisProximityRules implements ProximityRules {

    private static final Logger log = LoggerFactory.getLogger(RedisProximityRules.class);

    private final StringRedisTemplate redis;

    public RedisProximityRules(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public List<ProximityRule> rulesFor(String userId) {
        Set<String> others = redis.opsForSet().members("restricted:users:" + userId);
        if (others == null || others.isEmpty()) {
            return List.of();
        }
        return others.stream()
                .map(other -> new ProximityRule(other, threshold(userId, other)))
                .toList();
    }

    /** Seuil absent ou non numérique : le domaine décidera du sort de cette règle. */
    private Double threshold(String userId, String otherUserId) {
        String value = redis.opsForValue().get("restricted:threshold:" + userId + ":" + otherUserId);
        if (value == null) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            log.warn("Seuil invalide dans Redis pour {} / {} : {}", userId, otherUserId, value);
            return null;
        }
    }
}
