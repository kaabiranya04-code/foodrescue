package com.foodrescue.fooddonation.client;

import java.time.LocalDate;

public record CharityRequest(String donationId, String charityId, String restaurantName,
                             String foodType, double quantityKg, LocalDate donationDate) {
}
