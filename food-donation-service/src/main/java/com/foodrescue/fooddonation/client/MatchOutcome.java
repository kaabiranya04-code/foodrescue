package com.foodrescue.fooddonation.client;

public record MatchOutcome(boolean found, String charityId, String charityName, double score) {

    public static MatchOutcome matched(String charityId, String charityName, double score) {
        return new MatchOutcome(true, charityId, charityName, score);
    }

    public static MatchOutcome noMatch() {
        return new MatchOutcome(false, null, null, 0);
    }
}
