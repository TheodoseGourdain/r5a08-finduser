package r5a08.finduser.ms_proximity_detection.domain.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;
import r5a08.finduser.ms_proximity_detection.domain.model.ProximityRule;
import r5a08.finduser.ms_proximity_detection.domain.model.Violation;
import r5a08.finduser.ms_proximity_detection.domain.port.in.DetectProximityUseCase;
import r5a08.finduser.ms_proximity_detection.domain.port.out.PositionStore;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ProximityRules;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ViolationPublisher;

/**
 * Cœur du domaine : détection des violations de proximité.
 * Implémente le port primaire et ne dépend que du modèle et des ports secondaires.
 * Aucune annotation Spring : la classe est créée par config.DomainConfig.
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
        Objects.requireNonNull(position, "position");

        // 1. Une position qui n'est pas plus récente que la dernière connue est ignorée
        if (isOutdated(position)) {
            return;
        }

        // 2. Elle devient la dernière position connue de l'utilisateur
        positions.save(position);

        // 3. Vérifier chaque règle d'éloignement de l'utilisateur
        for (ProximityRule rule : rules.rulesFor(position.userId())) {
            detectViolation(position, rule).ifPresent(publisher::publish);
        }
    }

    /** Vrai si une position plus récente (ou de même instant) est déjà connue pour cet utilisateur. */
    private boolean isOutdated(Position position) {
        return positions.lastKnown(position.userId())
                .map(last -> !position.isNewerThan(last))
                .orElse(false);
    }

    /**
     * Violation de la règle par cette position, s'il y en a une.
     * Rien si la règle n'a pas de seuil, si la position de l'autre utilisateur
     * est inconnue, ou si la distance respecte le seuil.
     */
    private Optional<Violation> detectViolation(Position position, ProximityRule rule) {
        if (!rule.hasThreshold()) {
            return Optional.empty();
        }

        Optional<Position> otherPosition = positions.lastKnown(rule.otherUserId());
        if (otherPosition.isEmpty()) {
            return Optional.empty();
        }

        double distance = position.distanceTo(otherPosition.get());
        if (!rule.isViolatedAt(distance)) {
            return Optional.empty();
        }

        return Optional.of(new Violation(
                position.userId(),
                rule.otherUserId(),
                distance,
                rule.threshold(),
                Instant.now(clock)));
    }
}
