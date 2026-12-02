package r5a08.finduser.ms_proximity_detection.domain.model;

/**
 * Règle d'éloignement : l'utilisateur concerné doit rester à au moins
 * {@code threshold} mètres de {@code otherUserId}.
 *
 * Le seuil peut être absent (null) : la règle existe mais est incomplète
 * (seuil non défini ou invalide dans le stockage). C'est le domaine qui décide
 * de l'écarter, pas l'adaptateur.
 *
 * @param otherUserId utilisateur dont il faut rester éloigné
 * @param threshold   distance minimale en mètres, ou null si elle n'est pas définie
 */
public record ProximityRule(String otherUserId, Double threshold) {

    public ProximityRule {
        if (otherUserId == null || otherUserId.isBlank()) {
            throw new IllegalArgumentException("Une règle doit désigner un autre utilisateur.");
        }
    }

    /** Vrai si la règle a un seuil, donc si elle peut être vérifiée. */
    public boolean hasThreshold() {
        return threshold != null;
    }

    /**
     * Vrai si la distance donnée viole la règle : strictement inférieure au seuil.
     * Une règle sans seuil n'est jamais violée (elle ne peut pas être vérifiée).
     */
    public boolean isViolatedAt(double distance) {
        return hasThreshold() && distance < threshold;
    }
}
