package org.acme.creditcard;

import org.acme.DatabaseCleaner;
import org.acme.creditcard.repository.CreditCardRepository;
import org.acme.webhook.WebhookApiKeyConfig;
import org.acme.webhook.WebhookProvider;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.inject.Inject;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Tests for card use cases: current physical, create virtual, validate
 * physical,
 * cancel, reissue (with delivery/eligibility rules).
 */
@QuarkusTest
class CreditCardUseCaseTest {

  @Inject
  DatabaseCleaner databaseCleaner;

  @Inject
  CreditCardRepository creditCardRepository;

  @Inject
  WebhookApiKeyConfig webhookApiKeyConfig;

  @BeforeEach
  void cleanDatabase() {
    databaseCleaner.truncateAll();
  }

  private static final String TRANSPORT_API_KEY = "67e3835593a949b64186e2c5c13434f2881fc67f9a9067eb00f1599585133020";

  @SuppressWarnings("unchecked")
  private static String getTrackingCode(Map<String, Object> card) {
    Map<String, Object> delivery = (Map<String, Object>) card.get("delivery");
    return delivery != null ? (String) delivery.get("trackingCode") : null;
  }

  /**
   * Creates a customer with a unique valid CPF and email and returns account.id.
   * Each call is independent so tests can run in any order without CPF/email
   * conflicts.
   */
  private static String createCustomerAndGetAccountId() {
    String cpf = CpfTestHelper.generateValidCpf();
    String email = "card." + UUID.randomUUID() + "@example.com";
    String body = """
        {
          "name": "User Card",
          "email": "%s",
          "cpf": "%s",
          "birthDate": "1990-01-10",
          "gender": "FEMALE",
          "address": {
            "street": "Rua do Cartao",
            "number": "1",
            "neighborhood": "Centro",
            "city": "SP",
            "state": "SP",
            "zipCode": "01001000"
          }
        }
        """.formatted(email, cpf);
    return given()
        .contentType(ContentType.JSON)
        .body(body)
        .post("/customers")
        .then()
        .statusCode(201)
        .extract()
        .path("account.id").toString();
  }

  @Test
  void getPhysicalCard_afterCreateCustomer_returnsIdAndTracking() {
    String accountId = createCustomerAndGetAccountId();

    given()
        .when()
        .get("/creditcards/" + accountId + "/physical")
        .then()
        .statusCode(200)
        .body("id", notNullValue())
        .body("delivery.trackingCode", notNullValue());
  }

  @Test
  void createVirtual_whenPhysicalNotDelivered_returnsConflict() {
    String accountId = createCustomerAndGetAccountId();

    given()
        .contentType(ContentType.JSON)
        .when()
        .post("/creditcards/" + accountId + "/virtual")
        .then()
        .statusCode(409)
        .body("message", containsString("physical card has not been delivered"));
  }

  @Test
  void fullFlow_deliverValidateCreateVirtualCancelCreateVirtualAgain() {
    String accountId = createCustomerAndGetAccountId();

    Map<String, Object> current = given()
        .get("/creditcards/" + accountId + "/physical")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath()
        .getMap("$");
    String trackingCode = getTrackingCode(current);
    Long cardId = ((Number) current.get("id")).longValue();

    given()
        .header("x-api-key", TRANSPORT_API_KEY)
        .contentType(ContentType.JSON)
        .body("""
            {
              "tracking_id": "%s",
              "delivery_status": "DELIVERED",
              "delivery_date": "2025-01-15T10:00:00"
            }
            """.formatted(trackingCode))
        .post("/webhooks/card-transport/delivered")
        .then()
        .statusCode(200);

    given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/physical/" + cardId + "/validate")
        .then()
        .statusCode(204);

    Long virtualCardId = ((Number) given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/virtual")
        .then()
        .statusCode(200)
        .body("physical", equalTo(false))
        .body("status", equalTo("ACTIVE"))
        .extract()
        .path("id")).longValue();

    given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/cards/" + virtualCardId + "/cancel")
        .then()
        .statusCode(204);

    given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/virtual")
        .then()
        .statusCode(200)
        .body("physical", equalTo(false));
  }

  @Test
  void createVirtual_whenActiveVirtualExists_returnsConflict() {
    String accountId = createCustomerAndGetAccountId();
    Map<String, Object> current = given().get("/creditcards/" + accountId + "/physical")
        .then().statusCode(200).extract().jsonPath().getMap("$");
    String trackingCode = getTrackingCode(current);
    Long cardId = ((Number) current.get("id")).longValue();

    given()
        .header("x-api-key", TRANSPORT_API_KEY)
        .contentType(ContentType.JSON)
        .body("""
            {"tracking_id": "%s", "delivery_status": "DELIVERED", "delivery_date": "2025-01-15T10:00:00"}
            """.formatted(trackingCode))
        .post("/webhooks/card-transport/delivered")
        .then()
        .statusCode(200);
    given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/physical/" + cardId + "/validate")
        .then().statusCode(204);

    given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/virtual")
        .then().statusCode(200);
    given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/virtual")
        .then()
        .statusCode(409)
        .body("message", containsString("active or blocked virtual card"));
  }

  @Test
  void getPhysicalCard_accountNotFound_returns404() {
    given()
        .when()
        .get("/creditcards/999999/physical")
        .then()
        .statusCode(404)
        .body("message", notNullValue());
  }

  @Test
  void cancelCard_cardNotFound_returns404() {
    String accountId = createCustomerAndGetAccountId();
    given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/cards/999999/cancel")
        .then()
        .statusCode(404)
        .body("message", notNullValue());
  }

  @Test
  void deliveryWebhook_withValidKeyAndExistingTracking_returns200() {
    String accountId = createCustomerAndGetAccountId();
    Map<String, Object> current = given()
        .get("/creditcards/" + accountId + "/physical")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath()
        .getMap("$");
    String trackingCode = getTrackingCode(current);

    given()
        .header("x-api-key", TRANSPORT_API_KEY)
        .contentType(ContentType.JSON)
        .body("""
            {"tracking_id": "%s", "delivery_status": "DELIVERED", "delivery_date": "2025-01-15T10:00:00"}
            """.formatted(trackingCode))
        .post("/webhooks/card-transport/delivered")
        .then()
        .statusCode(200);
  }

  @Test
  void reissuePhysical_whenNotDelivered_returns409() {
    String accountId = createCustomerAndGetAccountId();

    given()
        .contentType(ContentType.JSON)
        .body("{\"reason\": \"LOST\"}")
        .post("/creditcards/" + accountId + "/physical/reissue")
        .then()
        .statusCode(409)
        .body("message", containsString("has not been delivered"));
  }

  @Test
  void reissuePhysical_whenDelivered_returns200AndNewCardHasTracking() {
    String accountId = createCustomerAndGetAccountId();
    Map<String, Object> current = given()
        .get("/creditcards/" + accountId + "/physical")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath()
        .getMap("$");
    String trackingCode = getTrackingCode(current);
    Long firstCardId = ((Number) current.get("id")).longValue();

    given()
        .header("x-api-key", TRANSPORT_API_KEY)
        .contentType(ContentType.JSON)
        .body("""
            {"tracking_id": "%s", "delivery_status": "DELIVERED", "delivery_date": "2025-01-15T10:00:00"}
            """.formatted(trackingCode))
        .post("/webhooks/card-transport/delivered")
        .then()
        .statusCode(200);

    Long newCardIdFromReissue = ((Number) given()
        .contentType(ContentType.JSON)
        .body("{\"reason\": \"LOST\"}")
        .post("/creditcards/" + accountId + "/physical/reissue")
        .then()
        .statusCode(200)
        .body("id", notNullValue())
        .body("physical", equalTo(true))
        .body("delivery.trackingCode", notNullValue())
        .extract()
        .path("id")).longValue();

    org.hamcrest.MatcherAssert.assertThat(newCardIdFromReissue, not(equalTo(firstCardId)));

    Map<String, Object> currentAfterReissue = given()
        .get("/creditcards/" + accountId + "/physical")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath()
        .getMap("$");
    org.hamcrest.MatcherAssert.assertThat(((Number) currentAfterReissue.get("id")).longValue(),
        equalTo(newCardIdFromReissue));
    org.hamcrest.MatcherAssert.assertThat(getTrackingCode(currentAfterReissue), notNullValue());
  }

  @Test
  void cvvRotationWebhook_withValidPayload_updatesCardCvv() {
    String accountId = createCustomerAndGetAccountId();
    Map<String, Object> current = given()
        .get("/creditcards/" + accountId + "/physical")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath()
        .getMap("$");
    String trackingCode = getTrackingCode(current);
    Long cardId = ((Number) current.get("id")).longValue();

    given()
        .header("x-api-key", TRANSPORT_API_KEY)
        .contentType(ContentType.JSON)
        .body("""
            {"tracking_id": "%s", "delivery_status": "DELIVERED", "delivery_date": "2025-01-15T10:00:00"}
            """.formatted(trackingCode))
        .post("/webhooks/card-transport/delivered")
        .then()
        .statusCode(200);
    given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/physical/" + cardId + "/validate")
        .then()
        .statusCode(204);

    Map<String, Object> virtualResponse = given()
        .contentType(ContentType.JSON)
        .post("/creditcards/" + accountId + "/virtual")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath()
        .getMap("$");
    String processorAccountId = (String) virtualResponse.get("processorAccountId");
    String processorCardId = (String) virtualResponse.get("processorCardId");
    org.hamcrest.MatcherAssert.assertThat(processorAccountId, notNullValue());
    org.hamcrest.MatcherAssert.assertThat(processorCardId, notNullValue());

    given()
        .header("x-api-key", webhookApiKeyConfig.getExpectedKey(WebhookProvider.PROCESSOR))
        .contentType(ContentType.JSON)
        .body("""
            {"account_id": "%s", "card_id": "%s", "next_cvv": 456, "expiration_date": "2026-12-01T00:00:00"}
            """.formatted(processorAccountId, processorCardId))
        .post("/webhooks/card-processor/cvv-rotated")
        .then()
        .statusCode(200);

    var card = creditCardRepository
        .find("processorCardId = ?1 and processorAccountId = ?2", processorCardId, processorAccountId)
        .firstResult();
    org.hamcrest.MatcherAssert.assertThat(card, notNullValue());
    org.hamcrest.MatcherAssert.assertThat(card.cvv, equalTo("456"));
  }
}
