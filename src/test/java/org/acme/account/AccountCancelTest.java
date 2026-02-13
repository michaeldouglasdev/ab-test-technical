package org.acme.account;

import org.acme.DatabaseCleaner;
import org.acme.creditcard.entity.CreditCardStatus;
import org.acme.creditcard.repository.CreditCardRepository;
import org.acme.account.entity.Account;
import org.acme.account.entity.AccountStatus;
import org.acme.account.repository.AccountRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.inject.Inject;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Tests for account cancellation: DELETE /accounts/{id} deactivates the account
 * and all associated cards.
 */
@QuarkusTest
class AccountCancelTest {

  @Inject
  DatabaseCleaner databaseCleaner;

  @Inject
  AccountRepository accountRepository;

  @Inject
  CreditCardRepository creditCardRepository;

  @BeforeEach
  void cleanDatabase() {
    databaseCleaner.truncateAll();
  }

  private static String createCustomerAndGetAccountId() {
    String cpf = org.acme.creditcard.CpfTestHelper.generateValidCpf();
    String email = "cancel." + UUID.randomUUID() + "@example.com";
    String body = """
        {
          "name": "User Cancel",
          "email": "%s",
          "cpf": "%s",
          "birthDate": "1990-01-10",
          "gender": "FEMALE",
          "address": {
            "street": "Rua Test",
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
  void deleteAccount_whenAccountExists_deactivatesAccountAndAllCards() {
    String accountIdStr = createCustomerAndGetAccountId();
    Long accountId = Long.valueOf(accountIdStr);

    given()
        .when()
        .delete("/accounts/" + accountId)
        .then()
        .statusCode(204);

    Account account = accountRepository.findById(accountId);
    org.hamcrest.MatcherAssert.assertThat(account, notNullValue());
    org.hamcrest.MatcherAssert.assertThat(account.status, equalTo(AccountStatus.CANCELLED));

    var cards = creditCardRepository.find("account.id = ?1", accountId).list();
    org.hamcrest.MatcherAssert.assertThat(cards, notNullValue());
    for (var card : cards) {
      org.hamcrest.MatcherAssert.assertThat(card.status, equalTo(CreditCardStatus.CANCELLED));
    }
  }

  @Test
  void deleteAccount_whenAccountNotFound_returns404() {
    given()
        .when()
        .delete("/accounts/999999")
        .then()
        .statusCode(404);
  }
}
