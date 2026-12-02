package r5a08.finduser.ms_proximity_detection.adapters.out.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import r5a08.finduser.ms_proximity_detection.domain.model.Violation;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ViolationPublisher;
import tools.jackson.databind.json.JsonMapper;

/** Publie les violations au format Kafka attendu par MS-Notification. */
@Component
public class KafkaViolationPublisher implements ViolationPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaViolationPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final String topic;

    public KafkaViolationPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                   JsonMapper jsonMapper,
                                   @Value("${app.kafka.topics.proximity-violation}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.topic = topic;
    }

    @Override
    public void publish(Violation violation) {
        try {
            ProximityViolationMessage message = ProximityViolationMessage.fromDomain(violation);
            String json = jsonMapper.writeValueAsString(message);

            kafkaTemplate.send(topic, message.userId(), json)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Échec de publication de {} sur {}", json, topic, ex);
                        } else {
                            log.info("Violation publiée sur {} (partition {}, offset {}) : {}", topic,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset(), json);
                        }
                    });
        } catch (Exception ex) {
            log.error("Impossible de publier la violation {} / {}", violation.userId(), violation.otherUserId(), ex);
        }
    }
}
