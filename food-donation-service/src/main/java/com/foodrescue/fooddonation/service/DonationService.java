package com.foodrescue.fooddonation.service;

import com.foodrescue.fooddonation.client.CharityGateway;
import com.foodrescue.fooddonation.client.CharityOutcome;
import com.foodrescue.fooddonation.client.CharityRequest;
import com.foodrescue.fooddonation.client.MatchCommand;
import com.foodrescue.fooddonation.client.MatchOutcome;
import com.foodrescue.fooddonation.client.MatchingApi;
import com.foodrescue.fooddonation.dto.CreateDonationRequest;
import com.foodrescue.fooddonation.dto.DonationResponse;
import com.foodrescue.fooddonation.exception.ConflictException;
import com.foodrescue.fooddonation.exception.NotFoundException;
import com.foodrescue.fooddonation.model.BatchStatus;
import com.foodrescue.fooddonation.model.Donation;
import com.foodrescue.fooddonation.model.DonationStatus;
import com.foodrescue.fooddonation.model.FoodBatch;
import com.foodrescue.fooddonation.model.Restaurant;
import com.foodrescue.fooddonation.repository.DonationRepository;
import com.foodrescue.fooddonation.repository.FoodBatchRepository;
import com.foodrescue.fooddonation.repository.RestaurantRepository;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orchestrateur : REST (entrée) -> gRPC (matching) -> SOAP (validation partenaire).
 * <ul>
 *   <li>matching indisponible : exception, transaction annulée (rien n'est enregistré), HTTP 503 ;</li>
 *   <li>aucune association compatible ou refus du partenaire : don FAILED, lot de nouveau disponible ;</li>
 *   <li>partenaire en panne (circuit breaker) : don PENDING_VALIDATION, lot réservé, rejouable ;</li>
 *   <li>succès : don COMPLETED avec numéro de reçu, lot DONATED.</li>
 * </ul>
 */
@Service
public class DonationService {

    private final DonationRepository donations;
    private final FoodBatchRepository batches;
    private final RestaurantRepository restaurants;
    private final MatchingApi matching;
    private final CharityGateway charity;

    public DonationService(DonationRepository donations, FoodBatchRepository batches,
                           RestaurantRepository restaurants, MatchingApi matching, CharityGateway charity) {
        this.donations = donations;
        this.batches = batches;
        this.restaurants = restaurants;
        this.matching = matching;
        this.charity = charity;
    }

    @Transactional
    public DonationResponse create(CreateDonationRequest request) {
        FoodBatch batch = findBatch(request.batchId());
        if (batch.getStatus() != BatchStatus.AVAILABLE) {
            throw new ConflictException("Le lot " + batch.getId() + " n'est plus disponible ("
                    + batch.getStatus() + ")");
        }
        Restaurant restaurant = findRestaurant(batch.getRestaurantId());

        batch.reserve();
        Donation donation = donations.save(new Donation(batch.getId(), batch.getQuantityKg()));

        // gRPC : si le matching est indisponible, l'exception annule toute la transaction (HTTP 503)
        MatchOutcome match = matching.findBestMatch(new MatchCommand(donation.getId(), batch.getFoodType(),
                batch.getQuantityKg(), restaurant.getCity(), hoursBeforeExpiry(batch)));
        if (!match.found()) {
            donation.fail("NO_MATCH : aucune association compatible");
            batch.release();
            return DonationResponse.from(donation);
        }
        donation.matched(match.charityId());

        applyCharityOutcome(donation, batch, restaurant);
        return DonationResponse.from(donation);
    }

    /** Rejoue la validation SOAP d'un don resté en PENDING_VALIDATION. */
    @Transactional
    public DonationResponse revalidate(String donationId) {
        Donation donation = findDonation(donationId);
        if (donation.getStatus() != DonationStatus.PENDING_VALIDATION) {
            throw new ConflictException("Le don " + donationId + " n'est pas en attente de validation ("
                    + donation.getStatus() + ")");
        }
        FoodBatch batch = findBatch(donation.getBatchId());
        applyCharityOutcome(donation, batch, findRestaurant(batch.getRestaurantId()));
        return DonationResponse.from(donation);
    }

    @Transactional(readOnly = true)
    public List<DonationResponse> list() {
        return donations.findAll().stream().map(DonationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DonationResponse get(String id) {
        return DonationResponse.from(findDonation(id));
    }

    private void applyCharityOutcome(Donation donation, FoodBatch batch, Restaurant restaurant) {
        CharityOutcome outcome = charity.confirm(new CharityRequest(donation.getId(), donation.getCharityId(),
                restaurant.getName(), batch.getFoodType(), batch.getQuantityKg(), LocalDate.now()));
        switch (outcome.type()) {
            case CONFIRMED -> {
                donation.complete(donation.getCharityId(), outcome.receiptNumber());
                batch.markDonated();
            }
            case REJECTED -> {
                donation.fail(outcome.reason());
                batch.release();
            }
            case UNAVAILABLE -> donation.markPendingValidation(outcome.reason());
        }
    }

    private int hoursBeforeExpiry(FoodBatch batch) {
        return (int) Math.max(0, Duration.between(Instant.now(), batch.getExpiresAt()).toHours());
    }

    private FoodBatch findBatch(String id) {
        return batches.findById(id).orElseThrow(() -> new NotFoundException("Lot introuvable : " + id));
    }

    private Donation findDonation(String id) {
        return donations.findById(id).orElseThrow(() -> new NotFoundException("Don introuvable : " + id));
    }

    private Restaurant findRestaurant(String id) {
        return restaurants.findById(id).orElseThrow(() -> new NotFoundException("Restaurant introuvable : " + id));
    }
}
