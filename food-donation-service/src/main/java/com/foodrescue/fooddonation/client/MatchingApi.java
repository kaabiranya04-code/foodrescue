package com.foodrescue.fooddonation.client;

/** Port vers le service de matching (implémenté en gRPC, remplaçable dans les tests). */
public interface MatchingApi {

    /** @throws MatchingUnavailableException si le service est injoignable ou trop lent */
    MatchOutcome findBestMatch(MatchCommand command);
}
