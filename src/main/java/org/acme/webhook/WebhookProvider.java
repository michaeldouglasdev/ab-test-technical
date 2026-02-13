package org.acme.webhook;

public enum WebhookProvider {

  TRANSPORT("transport"),
  PROCESSOR("processor");

  private final String configKey;

  WebhookProvider(String configKey) {
    this.configKey = configKey;
  }

  public String getConfigKey() {
    return configKey;
  }
}
