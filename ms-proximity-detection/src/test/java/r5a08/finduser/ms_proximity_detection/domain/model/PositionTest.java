package r5a08.finduser.ms_proximity_detection.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

/** Tests des règles portées par Position : distance, récence, validation. */
class PositionTest {

    private static final Instant T0 = Instant.parse("2026-12-02T09:00:00Z");

    private static final Position IUT = new Position("1", 47.6582, -2.7608, T0);
    private static final Position A_33_M = new Position("2", 47.6585, -2.7608, T0);
    private static final Position A_1_9_KM = new Position("2", 47.6750, -2.7608, T0);

    @Test
    void calcule_la_distance_en_metres() {
        assertEquals(33.36, IUT.distanceTo(A_33_M), 0.5);
        assertEquals(1868.07, IUT.distanceTo(A_1_9_KM), 1.0);
    }

    @Test
    void la_distance_est_symetrique_et_nulle_vers_soi_meme() {
        assertEquals(IUT.distanceTo(A_33_M), A_33_M.distanceTo(IUT), 1e-9);
        assertEquals(0.0, IUT.distanceTo(IUT), 1e-9);
    }

    @Test
    void une_position_posterieure_est_plus_recente() {
        Position plusTard = new Position("1", 47.6582, -2.7608, T0.plusSeconds(1));

        assertTrue(plusTard.isNewerThan(IUT));
        assertFalse(IUT.isNewerThan(plusTard));
    }

    @Test
    void une_position_au_meme_instant_n_est_pas_plus_recente() {
        Position memeInstant = new Position("1", 47.0, -2.0, T0);

        assertFalse(memeInstant.isNewerThan(IUT));
    }

    @Test
    void refuse_une_position_invalide() {
        assertThrows(IllegalArgumentException.class, () -> new Position(null, 47.0, -2.0, T0));
        assertThrows(IllegalArgumentException.class, () -> new Position(" ", 47.0, -2.0, T0));
        assertThrows(IllegalArgumentException.class, () -> new Position("1", 90.1, -2.0, T0));
        assertThrows(IllegalArgumentException.class, () -> new Position("1", 47.0, -180.1, T0));
        assertThrows(IllegalArgumentException.class, () -> new Position("1", 47.0, -2.0, null));
    }
}
