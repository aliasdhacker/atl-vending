package co.atlvending;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

/**
 * POST /machines/{id}/restock needs a body; leaving it out is a 400, not a 500.
 */
@QuarkusTest
class RestockValidationTest {

    @Test
    @TestSecurity(user = "alice", roles = "OPERATOR")
    void restockWithEmptyBodyIsRejected() {
        given()
                .contentType("application/json")
                .when().post("/machines/1/restock")
                .then()
                .statusCode(400);
    }

    @Test
    @TestSecurity(user = "alice", roles = "OPERATOR")
    void restockWithJsonNullIsRejected() {
        given()
                .contentType("application/json").body("null")
                .when().post("/machines/1/restock")
                .then()
                .statusCode(400);
    }
}
