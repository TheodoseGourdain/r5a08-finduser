package r5a08.finduser.ms_proximity_detection.domain.service;

import java.time.Clock;
import java.util.Objects;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;
import r5a08.finduser.ms_proximity_detection.domain.port.in.DetectProximityUseCase;
import r5a08.finduser.ms_proximity_detection.domain.port.out.PositionStore;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ProximityRules;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ViolationPublisher;

/**
 * Cœur du domaine : détection des violations de proximité.
 * Implémente le port primaire et ne dépend que du modèle et des ports secondaires.
 * Aucune annotation Spring : la classe est créée par config.DomainConfig.
 *
 * SQUELETTE (étape 0) : le constructeur est définitif, l'algorithme est à écrire (exercice 3).
 */
public class ProximityDetector implements DetectProximityUseCase {

    private final ProximityRules rules;
    private final PositionStore positions;
    private final ViolationPublisher publisher;
    private final Clock clock;

    public ProximityDetector(ProximityRules rules,
                             PositionStore positions,
                             ViolationPublisher publisher,
                             Clock clock) {
        this.rules = Objects.requireNonNull(rules);
        this.positions = Objects.requireNonNull(positions);
        this.publisher = Objects.requireNonNull(publisher);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public void onPositionUpdated(Position position) {
        // TODO exercice 3 (domaine) :
        // 1. ignorer la position si elle n'est pas plus récente que la dernière connue
        // 2. l'enregistrer
        // 3. pour chaque règle de l'utilisateur : écarter si pas de seuil ou position de l'autre inconnue,
        //    calculer la distance, publier une Violation (horodatée avec clock) si distance < seuil
    }
}
