package r5a08.finduser.ms_proximity_detection.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Position GPS d'un utilisateur à un instant donné.
 * Objet du domaine : Java pur, aucune annotation de framework.
 *
 * Le constructeur compact garantit qu'une Position est toujours valide :
 * un utilisateur, des coordonnées dans les bornes GPS et un instant.
 *
 * @param userId    identifiant de l'utilisateur
 * @param latitude  latitude en degrés, entre -90 et 90
 * @param longitude longitude en degrés, entre -180 et 180
 * @param timestamp instant de la mesure
 */
public record Position(String userId, double latitude, double longitude, Instant timestamp) {

    /** Rayon moyen de la Terre, en mètres. */
    private static final double EARTH_RADIUS_METERS = 6_371_000;

    public Position {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Une position doit avoir un utilisateur.");
        }
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("La latitude doit être comprise entre -90 et 90.");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("La longitude doit être comprise entre -180 et 180.");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Une position doit avoir un instant.");
        }
    }

    /**
     * Distance en mètres jusqu'à une autre position, avec la formule de Haversine
     * (distance à vol d'oiseau à la surface d'une sphère).
     */
    public double distanceTo(Position other) {
        Objects.requireNonNull(other, "other");

        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(other.latitude);
        double deltaLat = Math.toRadians(other.latitude - latitude);
        double deltaLon = Math.toRadians(other.longitude - longitude);

        double h = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

        return EARTH_RADIUS_METERS * 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
    }

    /**
     * Vrai si cette position est strictement plus récente que l'autre.
     * Deux positions au même instant ne sont pas « plus récentes » l'une que l'autre :
     * un doublon est donc considéré comme périmé.
     */
    public boolean isNewerThan(Position other) {
        Objects.requireNonNull(other, "other");
        return timestamp.isAfter(other.timestamp);
    }
}
