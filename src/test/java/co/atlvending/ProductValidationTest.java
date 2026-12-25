package co.atlvending;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/**
 * Lab 02 — Bean Validation on POST /products.
 */
@QuarkusTest
class ProductValidationTest {

    @Test
    void rejectsInvalidProduct() {
        given()
                .contentType("application/json")
                .body("{\"sku\":\"\",\"name\":\"\",\"priceCents\":-5}")
                .when().post("/products")
                .then()
                .statusCode(400);
    }

    @Test
    void acceptsValidProduct() {
        given()
                .contentType("application/json")
                .body("{\"sku\":\"TEST-1\",\"name\":\"Test Bar\",\"priceCents\":199}")
                .when().post("/products")
                .then()
                .statusCode(201);
    }

    @Test
    void rejectsDuplicateSkuWithConflict() {
        // COKE-12 is part of the seed data in import.sql.
        given()
                .contentType("application/json")
                .body("{\"sku\":\"COKE-12\",\"name\":\"Second Coke\",\"priceCents\":300}")
                .when().post("/products")
                .then()
                .statusCode(409)
                .body("error", equalTo("Product SKU already exists: COKE-12"));
    }
}
