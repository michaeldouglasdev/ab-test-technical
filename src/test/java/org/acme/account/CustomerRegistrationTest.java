package org.acme.account;

import org.acme.DatabaseCleaner;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.inject.Inject;
import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
class CustomerRegistrationTest {

  @Inject
  DatabaseCleaner databaseCleaner;

  @BeforeEach
  void cleanDatabase() {
    databaseCleaner.truncateAll();
  }

  @Test
  void createCustomer_returnsCreatedWithCustomerAndAccount() {
    String body = """
        {
          "name": "Maria Silva",
          "email": "maria.silva@example.com",
          "cpf": "529.982.247-25",
          "birthDate": "1990-05-15",
          "gender": "FEMALE",
          "address": {
            "street": "Rua das Flores",
            "number": "100",
            "complement": "Apto 42",
            "neighborhood": "Centro",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01310100"
          }
        }
        """;

    given()
        .contentType(JSON)
        .body(body)
        .when()
        .post("/customers")
        .then()
        .statusCode(201)
        .body("customer.id", notNullValue())
        .body("customer.name", is("Maria Silva"))
        .body("customer.email", is("maria.silva@example.com"))
        .body("customer.cpf", is("529.982.247-25"))
        .body("customer.birthDate", is("1990-05-15"))
        .body("customer.gender", is("FEMALE"))
        .body("account.id", notNullValue())
        .body("account.accountNumber", notNullValue())
        .body("account.type", is("CHECKING"));
  }

  @Test
  void createCustomer_withInvalidPayload_returnsBadRequest() {
    given()
        .contentType(JSON)
        .body("{}")
        .when()
        .post("/customers")
        .then()
        .statusCode(400);
  }

  @Test
  void createCustomer_withInvalidEmail_returnsBadRequest() {
    String body = """
        {
          "name": "João",
          "email": "invalid-email",
          "cpf": "111.444.777-35",
          "birthDate": "1985-01-20",
          "gender": "MALE",
          "address": {
            "street": "Av. Brasil",
            "number": "200",
            "neighborhood": "Jardins",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01415000"
          }
        }
        """;

    given()
        .contentType(JSON)
        .body(body)
        .when()
        .post("/customers")
        .then()
        .statusCode(400);
  }
}
