package org.acme.creditcard.exception;

/**
 * Thrown when a requested resource (account, card, delivery) does not exist.
 * Mapped to HTTP 404 with JSON {@code {"message": "..."}}.
 */
public class ResourceNotFoundException extends RuntimeException {

  public ResourceNotFoundException(String message) {
    super(message);
  }
}
