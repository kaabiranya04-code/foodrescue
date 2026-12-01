package com.foodrescue.fooddonation.client;

/** Résultat de la validation auprès du partenaire (jamais d'exception pour l'appelant). */
public record CharityOutcome(Type type, String receiptNumber, String reason) {

    public enum Type { CONFIRMED, REJECTED, UNAVAILABLE }

    public static CharityOutcome confirmed(String receiptNumber) {
        return new CharityOutcome(Type.CONFIRMED, receiptNumber, null);
    }

    public static CharityOutcome rejected(String reason) {
        return new CharityOutcome(Type.REJECTED, null, reason);
    }

    public static CharityOutcome unavailable(String reason) {
        return new CharityOutcome(Type.UNAVAILABLE, null, reason);
    }
}
