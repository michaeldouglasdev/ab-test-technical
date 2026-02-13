package org.acme.creditcard.dto;

import jakarta.validation.constraints.NotNull;

public class CreatePhysicalCreditCardRequest {

  @NotNull(message = "reason is required")
  public CreatePhysicalCreditCardReason reason;
}
