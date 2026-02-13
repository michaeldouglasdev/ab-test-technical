package org.acme.creditcard.client;

import java.time.Instant;


public record ProcessorCard(
        String processorAccountId,
        String processorCardId,
        String number,
        String cvv,
        String expirationDate,
        Instant cvvExpirationTime) {
}
