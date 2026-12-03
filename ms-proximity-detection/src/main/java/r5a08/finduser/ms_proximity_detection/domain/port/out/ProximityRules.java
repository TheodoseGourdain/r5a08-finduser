package r5a08.finduser.ms_proximity_detection.domain.port.out;

import java.util.List;

import r5a08.finduser.ms_proximity_detection.domain.model.ProximityRule;

/**
 * Port secondaire : accès aux règles d'éloignement.
 * Défini par le domaine, implémenté par un adaptateur (Redis).
 */
public interface ProximityRules {

    /**
     * Règles d'éloignement de l'utilisateur : les utilisateurs dont il doit rester
     * éloigné, avec leur seuil.
     *
     * Contrat pour les implémentations :
     * - renvoie une liste vide (jamais null) si l'utilisateur n'a aucune règle ;
     * - une règle dont le seuil est absent ou invalide est renvoyée avec un seuil null :
     *   c'est le domaine qui décide de l'écarter.
     */
    List<ProximityRule> rulesFor(String userId);
}
