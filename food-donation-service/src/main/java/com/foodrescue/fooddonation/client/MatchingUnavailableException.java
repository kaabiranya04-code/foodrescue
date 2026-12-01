package com.foodrescue.fooddonation.client;

/** Le service de matching ne répond pas (indisponible, deadline dépassé...). */
public class MatchingUnavailableException extends RuntimeException {

    public MatchingUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
