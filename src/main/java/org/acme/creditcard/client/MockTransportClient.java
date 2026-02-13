package org.acme.creditcard.client;

import jakarta.enterprise.context.ApplicationScoped;

import java.security.SecureRandom;

@ApplicationScoped
public class MockTransportClient implements TransportClient {

  private static final SecureRandom RANDOM = new SecureRandom();

  @Override
  public String startTransport() {
    return "TRK-" + Long.toHexString(RANDOM.nextLong() & Long.MAX_VALUE);
  }
}
