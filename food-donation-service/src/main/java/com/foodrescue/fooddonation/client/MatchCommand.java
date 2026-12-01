package com.foodrescue.fooddonation.client;

public record MatchCommand(String donationId, String foodType, double quantityKg,
                           String region, int hoursBeforeExpiry) {
}
