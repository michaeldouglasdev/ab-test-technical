package org.acme.webhook;

import jakarta.ws.rs.NameBinding;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Name-binding annotation to apply API Key validation per webhook endpoint.
 * The value indicates which provider's API key to validate (config key
 * {@code webhook.<provider.configKey>.api-key}).
 */
@NameBinding
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface WebhookSecured {

  /**
   * Provider whose API key will be validated. Must be set when used on an
   * endpoint.
   */
  WebhookProvider value();
}
