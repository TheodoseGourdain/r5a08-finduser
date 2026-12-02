package r5a08.finduser.ms_proximity_detection.domain.model;

import java.time.Instant;

/**
 * Violation de proximité détectée entre deux utilisateurs.
 *
 * La distance est conservée avec sa précision : l'arrondi au mètre exigé par
 * le format JSON d'échange est fait par l'adaptateur de publication.
 *
 * @param userId      utilisateur qui vient de se déplacer
 * @param otherUserId utilisateur dont il devait rester éloigné
 * @param distance    distance mesurée, en mètres
 * @param threshold   distance minimale à respecter, en mètres
 * @param detectedAt  instant de la détection
 */
public record Violation(String userId, String otherUserId, double distance, double threshold, Instant detectedAt) {

    public Violation {
        if (userId == null || userId.isBlank() || otherUserId == null || otherUserId.isBlank()) {
            throw new IllegalArgumentException("Une violation concerne deux utilisateurs.");
        }
        if (detectedAt == null) {
            throw new IllegalArgumentException("Une violation doit avoir un instant de détection.");
        }
    }
}
