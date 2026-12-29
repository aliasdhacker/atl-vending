package co.atlvending;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

/**
 * POST /products needs a body; leaving it out is a 400, not a 500.
 */
@QuarkusTest
class ProductBodyValidationTest {

    @Test
    void createWithEmptyBodyIsRejected() {
        given()
                .contentType("application/json")
                .when().post("/products")
                .then()
                .statusCode(400);
    }

    @Test
    void createWithJsonNullIsRejected() {
        given()
                .contentType("application/json").body("null")
                .when().post("/products")
                .then()
                .statusCode(400);
    }
}
