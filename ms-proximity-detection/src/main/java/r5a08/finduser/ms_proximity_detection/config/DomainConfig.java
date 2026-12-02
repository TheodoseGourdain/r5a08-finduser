package r5a08.finduser.ms_proximity_detection.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import r5a08.finduser.ms_proximity_detection.domain.port.in.DetectProximityUseCase;
import r5a08.finduser.ms_proximity_detection.domain.port.out.PositionStore;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ProximityRules;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ViolationPublisher;
import r5a08.finduser.ms_proximity_detection.domain.service.ProximityDetector;

/** Assemble le domaine sans y introduire de dépendance Spring. */
@Configuration
public class DomainConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DetectProximityUseCase detectProximity(ProximityRules rules,
                                           PositionStore positions,
                                           ViolationPublisher publisher,
                                           Clock clock) {
        return new ProximityDetector(rules, positions, publisher, clock);
    }
}
