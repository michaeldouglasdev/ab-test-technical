package org.acme.webhook;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Webhook API keys per provider. For production, override with env vars
 * (e.g. WEBHOOK_TRANSPORT_API_KEY, WEBHOOK_PROCESSOR_API_KEY).
 */
@ApplicationScoped
public class WebhookApiKeyConfig {

  @ConfigProperty(name = "webhook.transport.api-key")
  String transportApiKey;

  @ConfigProperty(name = "webhook.processor.api-key")
  String processorApiKey;

  public String getExpectedKey(WebhookProvider provider) {
    return switch (provider) {
      case TRANSPORT -> transportApiKey;
      case PROCESSOR -> processorApiKey;
    };
  }
}
