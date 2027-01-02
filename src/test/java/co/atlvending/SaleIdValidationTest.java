package co.atlvending;

import co.atlvending.domain.Sale;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A sale body that carries an id (a returned sale posted back) is a client error.
 */
@QuarkusTest
class SaleIdValidationTest {

    @Test
    void saleWithAnIdIsRejected() {
        long before = Sale.count();

        given()
                .contentType("application/json")
                .body("{\"id\":1,\"machineId\":1,\"productSku\":\"COKE-12\",\"priceCents\":250}")
                .when().post("/sales")
                .then()
                .statusCode(400)
                .body("error", containsString("id"));

        assertEquals(before, Sale.count());
    }
}
