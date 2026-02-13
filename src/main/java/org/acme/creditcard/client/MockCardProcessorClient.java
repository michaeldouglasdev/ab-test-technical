package org.acme.creditcard.client;

import jakarta.enterprise.context.ApplicationScoped;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.YearMonth;

/**
 * Mock implementation that returns random card details without calling any
 * external API.
 */
@ApplicationScoped
public class MockCardProcessorClient implements CardProcessorClient {

  private static final SecureRandom RANDOM = new SecureRandom();
  private static final int CARD_NUMBER_LENGTH = 16;
  private static final int CVV_LENGTH = 3;

  @Override
  public ProcessorCard registerCard() {
    String processorCardId = "card_" + Long.toHexString(RANDOM.nextLong() & Long.MAX_VALUE);
    String number = generateDigits(CARD_NUMBER_LENGTH);
    String cvv = generateDigits(CVV_LENGTH);
    YearMonth ym = YearMonth.now().plusYears(5);
    String expirationDate = String.format("%02d/%02d", ym.getMonthValue(), ym.getYear() % 100);
    Instant cvvExpirationTime = Instant.now().plusSeconds(365L * 24 * 60 * 60); // 1 year
    return new ProcessorCard("processor", processorCardId, number, cvv, expirationDate, cvvExpirationTime);
  }

  private static String generateDigits(int length) {
    StringBuilder sb = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      sb.append(RANDOM.nextInt(10));
    }
    return sb.toString();
  }
}
