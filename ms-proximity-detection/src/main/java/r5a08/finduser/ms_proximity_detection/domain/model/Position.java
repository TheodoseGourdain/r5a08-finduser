package r5a08.finduser.ms_proximity_detection.domain.model;

import java.time.Instant;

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

    // TODO exercice 3 (domaine) : double distanceTo(Position other) — formule de Haversine, en mètres
    // TODO exercice 3 (domaine) : boolean isNewerThan(Position other)
}
