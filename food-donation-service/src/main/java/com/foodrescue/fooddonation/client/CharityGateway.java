package com.foodrescue.fooddonation.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Protège les appels SOAP avec un circuit breaker Resilience4j (instance "charity").
 * <ul>
 *   <li>succès : CONFIRMED (reçu émis) ;</li>
 *   <li>refus métier : REJECTED (n'ouvre pas le circuit) ;</li>
 *   <li>panne / timeout / circuit ouvert : UNAVAILABLE, le don passe en PENDING_VALIDATION.</li>
 * </ul>
 */
@Component
public class CharityGateway {

    private static final Logger log = LoggerFactory.getLogger(CharityGateway.class);

    private final CharityApi api;
    private final CircuitBreakerRegistry registry;

    public CharityGateway(CharityApi api, CircuitBreakerRegistry registry) {
        this.api = api;
        this.registry = registry;
    }

    public CharityOutcome confirm(CharityRequest request) {
        CircuitBreaker circuitBreaker = registry.circuitBreaker("charity");
        try {
            String receipt = circuitBreaker.executeSupplier(() -> callPartner(request));
            return CharityOutcome.confirmed(receipt);
        } catch (CharityBusinessException e) {
            return CharityOutcome.rejected(e.getMessage());
        } catch (CallNotPermittedException e) {
            log.warn("Circuit 'charity' ouvert : appel SOAP evite pour le don {}", request.donationId());
            return CharityOutcome.unavailable("Circuit ouvert : partenaire indisponible, nouvel essai plus tard");
        } catch (RuntimeException e) {
            log.warn("Appel SOAP echoue pour le don {} : {}", request.donationId(), e.toString());
            return CharityOutcome.unavailable("Partenaire injoignable : " + e.getMessage());
        }
    }

    private String callPartner(CharityRequest request) {
        if (!api.isApproved(request.charityId())) {
            throw new CharityBusinessException(
                    "CHARITY_NOT_APPROVED : l'association " + request.charityId() + " n'est pas agreee");
        }
        String registrationId = api.register(request);
        return api.issueReceipt(registrationId);
    }
}
