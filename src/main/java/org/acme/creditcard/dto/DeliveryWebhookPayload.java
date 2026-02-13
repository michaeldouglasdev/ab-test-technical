package org.acme.creditcard.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Payload sent by the transport company with delivery status updates.
 * The transport sends only tracking_id and status data; multiple webhooks per
 * tracking_id as status changes.
 */
public class DeliveryWebhookPayload {

  @NotNull
  @JsonProperty("tracking_id")
  public String trackingId;

  @NotNull
  @JsonProperty("delivery_status")
  public String deliveryStatus;

  @NotNull
  @JsonProperty("delivery_date")
  public LocalDateTime deliveryDate;

  @JsonProperty("delivery_return_reason")
  public String deliveryReturnReason;

  @JsonProperty("delivery_address")
  public String deliveryAddress;
}
