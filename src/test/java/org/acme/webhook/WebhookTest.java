package org.acme.webhook;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import jakarta.inject.Inject;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
class WebhookTest {

  @Inject
  WebhookApiKeyConfig apiKeyConfig;

  private static final String DELIVERY_PAYLOAD = """
      {
        "tracking_id": "track-123",
        "delivery_status": "DELIVERED",
        "delivery_date": "2026-01-15T10:00:00"
      }
      """;

  private static final String CVV_ROTATION_PAYLOAD = """
      {
        "account_id": "proc-acc-1",
        "card_id": "proc-card-1",
        "next_cvv": 123,
        "expiration_date": "2027-06-01T00:00:00"
      }
      """;

  @Test
  void deliveryWebhook_withoutApiKey_returns401() {
    given()
        .contentType(ContentType.JSON)
        .body(DELIVERY_PAYLOAD)
        .when()
        .post("/webhooks/card-transport/delivered")
        .then()
        .statusCode(401)
        .body(containsString("Invalid or missing API Key"));
  }

  @Test
  void deliveryWebhook_withWrongApiKey_returns401() {
    given()
        .header("x-api-key", "wrong-key")
        .contentType(ContentType.JSON)
        .body(DELIVERY_PAYLOAD)
        .when()
        .post("/webhooks/card-transport/delivered")
        .then()
        .statusCode(401)
        .body(containsString("Invalid or missing API Key"));
  }

  @Test
  void deliveryWebhook_withTransportKeyForProcessorEndpoint_returns401() {
    given()
        .header("x-api-key", apiKeyConfig.getExpectedKey(WebhookProvider.TRANSPORT))
        .contentType(ContentType.JSON)
        .body(CVV_ROTATION_PAYLOAD)
        .when()
        .post("/webhooks/card-processor/cvv-rotated")
        .then()
        .statusCode(401)
        .body(containsString("Invalid or missing API Key"));
  }

  @Test
  void cvvRotationWebhook_withoutApiKey_returns401() {
    given()
        .contentType(ContentType.JSON)
        .body(CVV_ROTATION_PAYLOAD)
        .when()
        .post("/webhooks/card-processor/cvv-rotated")
        .then()
        .statusCode(401)
        .body(containsString("Invalid or missing API Key"));
  }

  @Test
  void cvvRotationWebhook_withWrongApiKey_returns401() {
    given()
        .header("x-api-key", "invalid-processor-key")
        .contentType(ContentType.JSON)
        .body(CVV_ROTATION_PAYLOAD)
        .when()
        .post("/webhooks/card-processor/cvv-rotated")
        .then()
        .statusCode(401)
        .body(containsString("Invalid or missing API Key"));
  }

  @Test
  void cvvRotationWebhook_withProcessorKeyForDeliveryEndpoint_returns401() {
    given()
        .header("x-api-key", apiKeyConfig.getExpectedKey(WebhookProvider.PROCESSOR))
        .contentType(ContentType.JSON)
        .body(DELIVERY_PAYLOAD)
        .when()
        .post("/webhooks/card-transport/delivered")
        .then()
        .statusCode(401)
        .body(containsString("Invalid or missing API Key"));
  }
}
