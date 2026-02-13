package org.acme.creditcard.exception;

/**
 * Thrown when the operation violates a business rule (e.g. physical not delivered,
 * virtual already active). Mapped to HTTP 409 Conflict with JSON {@code {"message": "..."}}.
 */
public class BusinessRuleException extends RuntimeException {

  public BusinessRuleException(String message) {
    super(message);
  }
}
