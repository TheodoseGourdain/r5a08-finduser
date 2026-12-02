package r5a08.finduser.ms_proximity_detection.domain.port.in;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;

/**
 * Port primaire : ce que l'extérieur peut demander au domaine.
 * Défini par le domaine, implémenté par le domaine (ProximityDetector),
 * appelé par les adaptateurs primaires (consommateur Kafka, API REST...).
 */
public interface DetectProximityUseCase {

    /**
     * Signale une nouvelle position d'un utilisateur. Le domaine la mémorise
     * (sauf si elle est plus ancienne que la dernière connue), vérifie les règles
     * d'éloignement et publie une violation pour chaque règle non respectée.
     */
    void onPositionUpdated(Position position);
}
