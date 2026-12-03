package r5a08.finduser.ms_proximity_detection.domain.fakes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import r5a08.finduser.ms_proximity_detection.domain.model.ProximityRule;
import r5a08.finduser.ms_proximity_detection.domain.port.out.ProximityRules;

/**
 * Fake du port ProximityRules : les règles sont déclarées par le test avec add().
 * Respecte le contrat du port : liste vide (jamais null) pour un utilisateur sans règle.
 */
public class ProximityRulesFake implements ProximityRules {

    private final Map<String, List<ProximityRule>> rules = new HashMap<>();

    /** Déclare que userId doit rester à au moins threshold mètres de otherUserId (threshold peut être null). */
    public ProximityRulesFake add(String userId, String otherUserId, Double threshold) {
        rules.computeIfAbsent(userId, id -> new ArrayList<>())
                .add(new ProximityRule(otherUserId, threshold));
        return this;
    }

    @Override
    public List<ProximityRule> rulesFor(String userId) {
        return List.copyOf(rules.getOrDefault(userId, List.of()));
    }
}
