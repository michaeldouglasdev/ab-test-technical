package org.acme.creditcard.exception;

/**
 * Thrown when the request is invalid (e.g. payload mismatch).
 * Mapped to HTTP 400 with JSON {@code {"message": "..."}}.
 */
public class BadRequestException extends RuntimeException {

  public BadRequestException(String message) {
    super(message);
  }
}
