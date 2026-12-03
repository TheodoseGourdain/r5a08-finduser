package r5a08.finduser.ms_proximity_detection.adapters.out.memory;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;
import r5a08.finduser.ms_proximity_detection.domain.port.out.PositionStore;

/** Stockage volatile des dernières positions, sans règle métier. */

@Component
@ConditionalOnProperty(name = "app.position-store", havingValue = "memory")
public class InMemoryPositionStore implements PositionStore {

    private final Map<String, Position> lastPositions = new ConcurrentHashMap<>();

    @Override
    public void save(Position position) {
        lastPositions.put(position.userId(), position);
    }

    @Override
    public Optional<Position> lastKnown(String userId) {
        return Optional.ofNullable(lastPositions.get(userId));
    }
}
