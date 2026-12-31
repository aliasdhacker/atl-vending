package co.atlvending;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

/**
 * A restock naming a SKU no product has (a typo) must not report success.
 */
@QuarkusTest
class RestockSkuValidationTest {

    @Test
    @TestSecurity(user = "alice", roles = "OPERATOR")
    void restockOfUnknownSkuIsRejected() {
        given()
                .contentType("application/json")
                .body("{\"sku\":\"COKE-21\",\"quantity\":5}")
                .when().post("/machines/1/restock")
                .then()
                .statusCode(400)
                .body("error", containsString("COKE-21"));
    }
}
