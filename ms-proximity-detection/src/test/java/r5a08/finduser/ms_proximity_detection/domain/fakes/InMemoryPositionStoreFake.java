package r5a08.finduser.ms_proximity_detection.domain.fakes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;
import r5a08.finduser.ms_proximity_detection.domain.port.out.PositionStore;

/**
 * Fake du port PositionStore, écrit à la main : une simple HashMap.
 * Ni Spring, ni Mockito : c'est une vraie implémentation, juste minimale.
 */
public class InMemoryPositionStoreFake implements PositionStore {

    private final Map<String, Position> positions = new HashMap<>();

    @Override
    public void save(Position position) {
        positions.put(position.userId(), position);
    }

    @Override
    public Optional<Position> lastKnown(String userId) {
        return Optional.ofNullable(positions.get(userId));
    }
}
