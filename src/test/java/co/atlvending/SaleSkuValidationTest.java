package co.atlvending;

import co.atlvending.domain.Sale;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A sale naming a SKU no product has (a typo) must not be recorded.
 */
@QuarkusTest
class SaleSkuValidationTest {

    @Test
    void saleOfUnknownSkuIsRejected() {
        given()
                .contentType("application/json")
                .body("{\"machineId\":1,\"productSku\":\"COKE-21\",\"priceCents\":250}")
                .when().post("/sales")
                .then()
                .statusCode(400)
                .body("error", containsString("COKE-21"));

        assertEquals(0, Sale.count("productSku", "COKE-21"));
    }

    @Test
    void saleOfKnownSkuIsRecorded() {
        given()
                .contentType("application/json")
                .body("{\"machineId\":1,\"productSku\":\"COKE-12\",\"priceCents\":250}")
                .when().post("/sales")
                .then()
                .statusCode(201);
    }
}
