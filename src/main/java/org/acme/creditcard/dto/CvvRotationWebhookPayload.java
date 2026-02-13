package org.acme.creditcard.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CvvRotationWebhookPayload {

  @NotNull
  @JsonProperty("account_id")
  public String accountId;

  @NotNull
  @JsonProperty("card_id")
  public String cardId;

  @NotNull
  @JsonProperty("next_cvv")
  public Integer nextCvv;

  @NotNull
  @JsonProperty("expiration_date")
  public LocalDateTime expirationDate;
}
