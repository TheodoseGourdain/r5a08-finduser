package r5a08.finduser.ms_proximity_detection.domain.fakes;

import java.util.ArrayList;
import java.util.List;

import r5a08.finduser.ms_proximity_detection.domain.model.Violation;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ViolationPublisher;

/**
 * Fake du port ViolationPublisher : il n'envoie rien, il enregistre les violations
 * publiées dans une liste, que le test peut ensuite inspecter.
 */
public class RecordingViolationPublisher implements ViolationPublisher {

    private final List<Violation> published = new ArrayList<>();

    @Override
    public void publish(Violation violation) {
        published.add(violation);
    }

    /** Violations publiées, dans l'ordre. */
    public List<Violation> published() {
        return List.copyOf(published);
    }
}
