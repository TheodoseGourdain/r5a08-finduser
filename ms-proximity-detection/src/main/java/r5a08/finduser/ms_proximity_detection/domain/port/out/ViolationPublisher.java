package r5a08.finduser.ms_proximity_detection.domain.port.out;

import r5a08.finduser.ms_proximity_detection.domain.model.Violation;

/**
 * Port secondaire : publication des violations détectées.
 * Défini par le domaine, implémenté par un adaptateur (producteur Kafka).
 */
public interface ViolationPublisher {

    /**
     * Publie une violation.
     * Contrat pour les implémentations : ne lève pas d'exception en cas d'échec
     * de publication, l'erreur est journalisée par l'adaptateur.
     */
    void publish(Violation violation);
}
