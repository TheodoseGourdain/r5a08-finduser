package r5a08.finduser.ms_proximity_detection.adapters.in.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import r5a08.finduser.ms_proximity_detection.domain.model.Position;
import r5a08.finduser.ms_proximity_detection.domain.port.in.DetectProximityUseCase;
import tools.jackson.databind.json.JsonMapper;

/** Reçoit les positions Kafka et les transmet au port d'entrée du domaine. */
@Component
public class LocationUpdatedListener {

    private static final Logger log = LoggerFactory.getLogger(LocationUpdatedListener.class);

    private final DetectProximityUseCase detectProximity;
    private final JsonMapper jsonMapper;

    public LocationUpdatedListener(DetectProximityUseCase detectProximity, JsonMapper jsonMapper) {
        this.detectProximity = detectProximity;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "${app.kafka.topics.location-updated}")
    public void onMessage(String message) {
        Position position;
        try {
            position = jsonMapper.readValue(message, LocationUpdatedMessage.class).toDomain();
        } catch (RuntimeException ex) {
            log.warn("Message ignoré, format invalide : {} ({})", message, ex.getMessage());
            return;
        }
        log.info("Position reçue : {}", position);
        detectProximity.onPositionUpdated(position);
    }
}
