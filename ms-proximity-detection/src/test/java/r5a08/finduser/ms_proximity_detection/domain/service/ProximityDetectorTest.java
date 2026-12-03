package r5a08.finduser.ms_proximity_detection.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import r5a08.finduser.ms_proximity_detection.domain.fakes.InMemoryPositionStoreFake;
import r5a08.finduser.ms_proximity_detection.domain.fakes.ProximityRulesFake;
import r5a08.finduser.ms_proximity_detection.domain.fakes.RecordingViolationPublisher;
import r5a08.finduser.ms_proximity_detection.domain.model.Position;
import r5a08.finduser.ms_proximity_detection.domain.model.Violation;

/**
 * Tests unitaires de ProximityDetector, sans framework :
 * des fakes écrits à la main pour les trois ports, et une horloge fixe.
 */
class ProximityDetectorTest {

    /** Instant « maintenant » imposé par l'horloge fixe : l'heure de détection attendue. */
    private static final Instant NOW = Instant.parse("2026-12-02T10:00:00Z");

    /** Instant de base des positions (antérieur à NOW). */
    private static final Instant T0 = Instant.parse("2026-12-02T09:00:00Z");

    // Coordonnées de test : IUT de Vannes, un point à 33 m au nord, un point à 1,9 km au nord
    private static final double IUT_LAT = 47.6582;
    private static final double IUT_LON = -2.7608;
    private static final double LAT_33_M = 47.6585;
    private static final double LAT_1_9_KM = 47.6750;

    private InMemoryPositionStoreFake positions;
    private ProximityRulesFake rules;
    private RecordingViolationPublisher publisher;
    private ProximityDetector detector;

    @BeforeEach
    void setUp() {
        positions = new InMemoryPositionStoreFake();
        rules = new ProximityRulesFake();
        publisher = new RecordingViolationPublisher();
        detector = new ProximityDetector(rules, positions, publisher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    /** Position d'un utilisateur, à la longitude de l'IUT, minutesAfterT0 minutes après T0. */
    private static Position position(String userId, double latitude, int minutesAfterT0) {
        return new Position(userId, latitude, IUT_LON, T0.plusSeconds(60L * minutesAfterT0));
    }

    // ----- Les cinq cas demandés par le sujet -----

    @Test
    void publie_une_violation_quand_la_distance_est_sous_le_seuil() {
        rules.add("2", "1", 100.0);
        positions.save(position("1", IUT_LAT, 0));

        detector.onPositionUpdated(position("2", LAT_33_M, 1));

        List<Violation> violations = publisher.published();
        assertEquals(1, violations.size());
        Violation violation = violations.get(0);
        assertEquals("2", violation.userId());
        assertEquals("1", violation.otherUserId());
        assertEquals(33.36, violation.distance(), 0.5);
        assertEquals(100.0, violation.threshold(), 0.0);
        assertEquals(NOW, violation.detectedAt());
    }

    @Test
    void ne_publie_rien_quand_la_distance_est_au_dessus_du_seuil() {
        rules.add("2", "1", 100.0);
        positions.save(position("1", IUT_LAT, 0));

        detector.onPositionUpdated(position("2", LAT_1_9_KM, 1));

        assertTrue(publisher.published().isEmpty());
    }

    @Test
    void ne_publie_rien_quand_la_position_de_l_autre_utilisateur_est_inconnue() {
        rules.add("2", "1", 100.0);

        Position position = position("2", LAT_33_M, 1);
        detector.onPositionUpdated(position);

        assertTrue(publisher.published().isEmpty());
        assertEquals(position, positions.lastKnown("2").orElseThrow(), "la position est quand même enregistrée");
    }

    @Test
    void ignore_une_regle_sans_seuil() {
        rules.add("2", "1", null);
        positions.save(position("1", IUT_LAT, 0));

        detector.onPositionUpdated(position("2", LAT_33_M, 1));

        assertTrue(publisher.published().isEmpty());
    }

    @Test
    void ignore_une_position_plus_ancienne_que_la_derniere_connue() {
        rules.add("2", "1", 100.0);
        positions.save(position("1", IUT_LAT, 0));
        Position recente = position("2", LAT_1_9_KM, 10);
        positions.save(recente);

        // Position plus ancienne, et qui serait en violation si elle était prise en compte
        detector.onPositionUpdated(position("2", LAT_33_M, 5));

        assertTrue(publisher.published().isEmpty());
        assertEquals(recente, positions.lastKnown("2").orElseThrow(), "la position récente n'est pas écrasée");
    }

    // ----- Cas complémentaires -----

    @Test
    void ignore_une_position_au_meme_instant_que_la_derniere_connue() {
        rules.add("2", "1", 100.0);
        positions.save(position("1", IUT_LAT, 0));
        Position connue = position("2", LAT_1_9_KM, 5);
        positions.save(connue);

        detector.onPositionUpdated(position("2", LAT_33_M, 5));

        assertTrue(publisher.published().isEmpty());
        assertEquals(connue, positions.lastKnown("2").orElseThrow());
    }

    @Test
    void enregistre_une_position_plus_recente() {
        positions.save(position("2", LAT_1_9_KM, 0));
        Position nouvelle = position("2", LAT_33_M, 5);

        detector.onPositionUpdated(nouvelle);

        assertEquals(nouvelle, positions.lastKnown("2").orElseThrow());
    }

    @Test
    void ne_publie_rien_pour_un_utilisateur_sans_regle() {
        positions.save(position("1", IUT_LAT, 0));

        detector.onPositionUpdated(position("3", LAT_33_M, 1));

        assertTrue(publisher.published().isEmpty());
    }

    @Test
    void ne_publie_que_les_regles_violees_quand_il_y_en_a_plusieurs() {
        rules.add("2", "1", 100.0).add("2", "4", 100.0);
        positions.save(position("1", IUT_LAT, 0));     // à 33 m de la future position de 2
        positions.save(position("4", LAT_1_9_KM, 0));  // à environ 1,8 km

        detector.onPositionUpdated(position("2", LAT_33_M, 1));

        List<Violation> violations = publisher.published();
        assertEquals(1, violations.size());
        assertEquals("1", violations.get(0).otherUserId());
    }
}
