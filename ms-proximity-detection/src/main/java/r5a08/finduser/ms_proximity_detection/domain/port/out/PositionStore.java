package r5a08.finduser.ms_proximity_detection.domain.port.out;

import java.util.Optional;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;

/**
 * Port secondaire : mémoire des dernières positions connues.
 * Défini par le domaine, implémenté par un adaptateur (mémoire, Redis...).
 *
 * Simple stockage, sans règle métier : c'est le domaine qui décide si une position
 * doit être enregistrée (par exemple, qu'elle n'est pas plus ancienne que la dernière).
 */
public interface PositionStore {

    /** Enregistre la position comme dernière position connue de son utilisateur (remplace la précédente). */
    void save(Position position);

    /** Dernière position connue de l'utilisateur, ou Optional.empty() si aucune. */
    Optional<Position> lastKnown(String userId);
}
