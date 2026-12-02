package r5a08.finduser.ms_proximity_detection.domain.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests de la comparaison au seuil portée par ProximityRule. */
class ProximityRuleTest {

    private final ProximityRule rule = new ProximityRule("1", 100.0);

    @Test
    void est_violee_sous_le_seuil() {
        assertTrue(rule.isViolatedAt(99.9));
    }

    @Test
    void n_est_pas_violee_exactement_au_seuil() {
        assertFalse(rule.isViolatedAt(100.0));
    }

    @Test
    void n_est_pas_violee_au_dessus_du_seuil() {
        assertFalse(rule.isViolatedAt(100.1));
    }

    @Test
    void une_regle_sans_seuil_n_est_jamais_violee() {
        ProximityRule sansSeuil = new ProximityRule("1", null);

        assertFalse(sansSeuil.hasThreshold());
        assertFalse(sansSeuil.isViolatedAt(0.0));
    }

    @Test
    void refuse_une_regle_sans_autre_utilisateur() {
        assertThrows(IllegalArgumentException.class, () -> new ProximityRule(" ", 100.0));
    }
}
