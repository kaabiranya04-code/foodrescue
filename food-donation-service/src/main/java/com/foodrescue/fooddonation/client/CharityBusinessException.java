package com.foodrescue.fooddonation.client;

/** Refus métier du partenaire (SOAP Fault "Client", association non agréée...) : pas une panne. */
public class CharityBusinessException extends RuntimeException {

    public CharityBusinessException(String message) {
        super(message);
    }
}
