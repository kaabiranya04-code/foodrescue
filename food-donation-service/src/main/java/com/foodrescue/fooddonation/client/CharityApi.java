package com.foodrescue.fooddonation.client;

/** Les 3 opérations SOAP du partenaire (implémentation réelle : CharitySoapClient). */
public interface CharityApi {

    /** @throws CharityBusinessException si l'association est inconnue */
    boolean isApproved(String charityId);

    /** Idempotent côté partenaire (clé : donationId). @return registrationId */
    String register(CharityRequest request);

    /** Idempotent côté partenaire. @return numéro de reçu */
    String issueReceipt(String registrationId);
}
