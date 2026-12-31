package co.atlvending;

import co.atlvending.service.InventoryService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;

/**
 * POST /sales rejects bad input before anything is saved or published.
 */
@QuarkusTest
class SaleValidationTest {

    @InjectMock
    InventoryService inventory;

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"machineId\":1,\"productSku\":\"COKE-12\",\"priceCents\":-250}",
            "{\"machineId\":1,\"productSku\":\"COKE-12\",\"priceCents\":0}",
            "{\"machineId\":1,\"productSku\":\"COKE-12\"}",
            "{\"productSku\":\"COKE-12\",\"priceCents\":250}",
            "{\"machineId\":1,\"priceCents\":250}",
            "{\"machineId\":1,\"productSku\":\" \",\"priceCents\":250}",
            ""
    })
    void rejectsInvalidSale(String body) {
        given()
                .contentType("application/json")
                .body(body)
                .when().post("/sales")
                .then()
                .statusCode(400);
    }

    @Test
    void unknownMachineReturns404() {
        when(inventory.find(999L)).thenReturn(Optional.empty());
        given()
                .contentType("application/json")
                .body("{\"machineId\":999,\"productSku\":\"COKE-12\",\"priceCents\":250}")
                .when().post("/sales")
                .then()
                .statusCode(404)
                .body("error", containsString("999"));
    }
}
