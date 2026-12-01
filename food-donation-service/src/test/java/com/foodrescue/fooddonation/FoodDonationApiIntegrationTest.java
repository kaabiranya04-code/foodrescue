package com.foodrescue.fooddonation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.foodrescue.fooddonation.client.CharityGateway;
import com.foodrescue.fooddonation.client.CharityOutcome;
import com.foodrescue.fooddonation.client.MatchOutcome;
import com.foodrescue.fooddonation.client.MatchingApi;
import com.foodrescue.fooddonation.client.MatchingUnavailableException;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests d'integration de l'API REST et de l'orchestration.
 * Le service de matching (gRPC) et le partenaire (SOAP) sont simules par des mocks.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FoodDonationApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private MatchingApi matching;

    @MockBean
    private CharityGateway charity;

    @BeforeEach
    void defaultScenario() {
        when(matching.findBestMatch(any()))
                .thenReturn(MatchOutcome.matched("CH-0001", "Association Amal", 80.0));
        when(charity.confirm(any())).thenReturn(CharityOutcome.confirmed("REC-2026-TEST"));
    }

    // ---------------------------------------------------------------- helpers
    private String post(String url, String json, int expectedStatus) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString();
    }

    private String createRestaurant() throws Exception {
        String body = post("/api/v1/restaurants",
                "{\"name\":\"Boulangerie El Baraka\",\"city\":\"Sfax\",\"contactEmail\":\"contact@elbaraka.tn\"}", 201);
        String id = JsonPath.read(body, "$.id");
        return id;
    }

    private String createBatch(String restaurantId, double kg) throws Exception {
        String body = post("/api/v1/food-batches",
                "{\"restaurantId\":\"" + restaurantId + "\",\"foodType\":\"khobz\",\"quantityKg\":" + kg
                        + ",\"expiresAt\":\"2099-01-01T00:00:00Z\"}", 201);
        String id = JsonPath.read(body, "$.id");
        return id;
    }

    private String newBatch(double kg) throws Exception {
        return createBatch(createRestaurant(), kg);
    }

    private String donationId(String donationJson) {
        String id = JsonPath.read(donationJson, "$.id");
        return id;
    }

    private double impactKg() throws Exception {
        String body = mvc.perform(get("/api/v1/impact")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number kg = JsonPath.read(body, "$.kgSaved");
        return kg.doubleValue();
    }

    private void assertBatchStatus(String batchId, String expected) throws Exception {
        mvc.perform(get("/api/v1/food-batches/" + batchId)).andExpect(jsonPath("$.status").value(expected));
    }

    // ------------------------------------------------------------- validation
    @Test
    void createRestaurant_withInvalidEmail_returns400() throws Exception {
        mvc.perform(post("/api/v1/restaurants").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"city\":\"Sfax\",\"contactEmail\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.contactEmail").exists());
    }

    @Test
    void createBatch_forUnknownRestaurant_returns404() throws Exception {
        post("/api/v1/food-batches",
                "{\"restaurantId\":\"inconnu\",\"foodType\":\"khobz\",\"quantityKg\":10,"
                        + "\"expiresAt\":\"2099-01-01T00:00:00Z\"}", 404);
    }

    @Test
    void createBatch_withNegativeQuantity_returns400() throws Exception {
        String restaurantId = createRestaurant();
        post("/api/v1/food-batches",
                "{\"restaurantId\":\"" + restaurantId + "\",\"foodType\":\"khobz\",\"quantityKg\":-5,"
                        + "\"expiresAt\":\"2099-01-01T00:00:00Z\"}", 400);
    }

    @Test
    void createDonation_forUnknownBatch_returns404() throws Exception {
        post("/api/v1/donations", "{\"batchId\":\"inconnu\"}", 404);
    }

    // ----------------------------------------------------------- orchestration
    @Test
    void donation_happyPath_isCompletedWithReceiptAndCountsInImpact() throws Exception {
        double before = impactKg();
        String batchId = newBatch(20);

        String body = post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 201);

        assertThat((String) JsonPath.read(body, "$.status")).isEqualTo("COMPLETED");
        assertThat((String) JsonPath.read(body, "$.charityId")).isEqualTo("CH-0001");
        assertThat((String) JsonPath.read(body, "$.receiptNumber")).isEqualTo("REC-2026-TEST");
        assertBatchStatus(batchId, "DONATED");
        assertThat(impactKg() - before).isCloseTo(20.0, within(0.01));
    }

    @Test
    void secondDonationOnSameBatch_returns409() throws Exception {
        String batchId = newBatch(15);
        post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 201);

        post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 409);
    }

    @Test
    void partnerDown_donationIsPendingValidation_thenRevalidated() throws Exception {
        double before = impactKg();
        String batchId = newBatch(30);
        when(charity.confirm(any())).thenReturn(CharityOutcome.unavailable("partenaire hors service"));

        String pending = post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 201);

        assertThat((String) JsonPath.read(pending, "$.status")).isEqualTo("PENDING_VALIDATION");
        assertThat((String) JsonPath.read(pending, "$.statusReason")).contains("hors service");
        assertBatchStatus(batchId, "RESERVED");
        assertThat(impactKg()).as("un don en attente ne compte pas encore").isEqualTo(before);

        // le partenaire est de retour : on rejoue la validation
        when(charity.confirm(any())).thenReturn(CharityOutcome.confirmed("REC-2026-RETRY"));
        String revalidated = post("/api/v1/donations/" + donationId(pending) + "/revalidate", "", 200);

        assertThat((String) JsonPath.read(revalidated, "$.status")).isEqualTo("COMPLETED");
        assertThat((String) JsonPath.read(revalidated, "$.receiptNumber")).isEqualTo("REC-2026-RETRY");
        assertBatchStatus(batchId, "DONATED");
        assertThat(impactKg() - before).isCloseTo(30.0, within(0.01));
    }

    @Test
    void partnerRejectsCharity_donationFails_andBatchIsReleased() throws Exception {
        String batchId = newBatch(12);
        when(charity.confirm(any())).thenReturn(CharityOutcome.rejected("CHARITY_NOT_APPROVED"));

        String body = post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 201);

        assertThat((String) JsonPath.read(body, "$.status")).isEqualTo("FAILED");
        assertThat((String) JsonPath.read(body, "$.statusReason")).contains("CHARITY_NOT_APPROVED");
        assertBatchStatus(batchId, "AVAILABLE");
    }

    @Test
    void noCompatibleCharity_donationFails_andBatchIsReleased() throws Exception {
        String batchId = newBatch(12);
        when(matching.findBestMatch(any())).thenReturn(MatchOutcome.noMatch());

        String body = post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 201);

        assertThat((String) JsonPath.read(body, "$.status")).isEqualTo("FAILED");
        assertThat((String) JsonPath.read(body, "$.statusReason")).contains("NO_MATCH");
        assertBatchStatus(batchId, "AVAILABLE");
    }

    @Test
    void matchingDown_returns503_andNothingIsSaved() throws Exception {
        String batchId = newBatch(18);
        when(matching.findBestMatch(any())).thenThrow(new MatchingUnavailableException("matching hors ligne", null));

        post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 503);

        assertBatchStatus(batchId, "AVAILABLE");

        // une fois le matching revenu, le meme lot peut etre donne
        when(matching.findBestMatch(any())).thenReturn(MatchOutcome.matched("CH-0002", "Croissant-Rouge", 70.0));
        post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 201);
    }

    @Test
    void revalidate_onCompletedDonation_returns409() throws Exception {
        String batchId = newBatch(10);
        String body = post("/api/v1/donations", "{\"batchId\":\"" + batchId + "\"}", 201);

        post("/api/v1/donations/" + donationId(body) + "/revalidate", "", 409);
    }

    @Test
    void openApiDocumentation_listsTheEndpoints() throws Exception {
        String docs = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(docs).contains("/api/v1/donations", "/api/v1/food-batches", "/api/v1/impact",
                "/api/v1/donations/{id}/revalidate");
    }
}
