package org.acme.creditcard.exception;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Standard JSON body for API errors (4xx).
 */
public class ErrorResponse {

  @JsonProperty("message")
  public String message;

  public ErrorResponse() {}

  public ErrorResponse(String message) {
    this.message = message;
  }
}
