package r5a08.finduser.ms_proximity_detection.adapters.in.kafka;

import java.time.Instant;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;

/**
 * Format JSON reçu sur le topic user.location.updated.
 */
public record LocationUpdatedMessage(String userId, double latitude, double longitude, String timestamp) {

    /** Convertit le message en position du domaine, ou lève une exception s'il est invalide. */
    public Position toDomain() {
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp manquant");
        }
        return new Position(userId, latitude, longitude, Instant.parse(timestamp));
    }
}
