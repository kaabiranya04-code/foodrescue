package com.foodrescue.fooddonation;

import static org.assertj.core.api.Assertions.assertThat;

import com.foodrescue.fooddonation.client.CharityApi;
import com.foodrescue.fooddonation.client.CharityBusinessException;
import com.foodrescue.fooddonation.client.CharityGateway;
import com.foodrescue.fooddonation.client.CharityOutcome;
import com.foodrescue.fooddonation.client.CharityRequest;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Tests du circuit breaker (sans réseau : le partenaire SOAP est simulé). */
class CharityGatewayTest {

    /** Faux partenaire : on choisit s'il répond, refuse ou tombe en panne. */
    static class StubPartner implements CharityApi {
        int calls;
        boolean approved = true;
        RuntimeException failure;

        @Override
        public boolean isApproved(String charityId) {
            calls++;
            if (failure != null) {
                throw failure;
            }
            return approved;
        }

        @Override
        public String register(CharityRequest request) {
            return "reg-1";
        }

        @Override
        public String issueReceipt(String registrationId) {
            return "REC-2026-ABC";
        }
    }

    private static final CharityRequest REQUEST =
            new CharityRequest("D-1", "CH-0001", "El Baraka", "khobz", 20, LocalDate.of(2026, 11, 23));

    private CircuitBreakerRegistry registry() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .ignoreExceptions(CharityBusinessException.class)
                .build();
        return CircuitBreakerRegistry.of(config);
    }

    @Test
    void confirmed_whenPartnerAnswers() {
        CharityGateway gateway = new CharityGateway(new StubPartner(), registry());

        CharityOutcome outcome = gateway.confirm(REQUEST);

        assertThat(outcome.type()).isEqualTo(CharityOutcome.Type.CONFIRMED);
        assertThat(outcome.receiptNumber()).isEqualTo("REC-2026-ABC");
    }

    @Test
    void rejected_whenCharityIsNotApproved() {
        StubPartner partner = new StubPartner();
        partner.approved = false;
        CharityGateway gateway = new CharityGateway(partner, registry());

        assertThat(gateway.confirm(REQUEST).type()).isEqualTo(CharityOutcome.Type.REJECTED);
    }

    @Test
    void unavailable_whenPartnerIsDown() {
        StubPartner partner = new StubPartner();
        partner.failure = new RuntimeException("connexion refusee");
        CharityGateway gateway = new CharityGateway(partner, registry());

        CharityOutcome outcome = gateway.confirm(REQUEST);

        assertThat(outcome.type()).isEqualTo(CharityOutcome.Type.UNAVAILABLE);
        assertThat(outcome.reason()).contains("connexion refusee");
    }

    @Test
    void circuitOpensAfterRepeatedFailures_andStopsCallingThePartner() {
        StubPartner partner = new StubPartner();
        partner.failure = new RuntimeException("panne");
        CircuitBreakerRegistry registry = registry();
        CharityGateway gateway = new CharityGateway(partner, registry);

        gateway.confirm(REQUEST);
        gateway.confirm(REQUEST);
        assertThat(registry.circuitBreaker("charity").getState()).isEqualTo(CircuitBreaker.State.OPEN);
        assertThat(partner.calls).isEqualTo(2);

        CharityOutcome outcome = gateway.confirm(REQUEST);

        assertThat(outcome.type()).isEqualTo(CharityOutcome.Type.UNAVAILABLE);
        assertThat(outcome.reason()).contains("Circuit ouvert");
        assertThat(partner.calls).as("le partenaire n'est plus appele quand le circuit est ouvert").isEqualTo(2);
    }

    @Test
    void businessRejectionsNeverOpenTheCircuit() {
        StubPartner partner = new StubPartner();
        partner.approved = false;
        CircuitBreakerRegistry registry = registry();
        CharityGateway gateway = new CharityGateway(partner, registry);

        for (int i = 0; i < 10; i++) {
            gateway.confirm(REQUEST);
        }

        assertThat(registry.circuitBreaker("charity").getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        assertThat(partner.calls).isEqualTo(10);
    }
}
