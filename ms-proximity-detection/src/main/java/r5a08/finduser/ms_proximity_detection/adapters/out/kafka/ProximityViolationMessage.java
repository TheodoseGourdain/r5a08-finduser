package r5a08.finduser.ms_proximity_detection.adapters.out.kafka;

import java.time.temporal.ChronoUnit;

import r5a08.finduser.ms_proximity_detection.domain.model.Violation;

/** Format JSON publié sur proximity.violation.detected. */
public record ProximityViolationMessage(String userId, String otherUserId, long distance,
                                        double threshold, String timestamp) {

    public static ProximityViolationMessage fromDomain(Violation violation) {
        return new ProximityViolationMessage(
                violation.userId(),
                violation.otherUserId(),
                Math.round(violation.distance()),
                violation.threshold(),
                violation.detectedAt().truncatedTo(ChronoUnit.SECONDS).toString());
    }
}
