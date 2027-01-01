package co.atlvending;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

/**
 * POST /machines assigns the id itself; a client-supplied id is a 400, not a 500.
 */
@QuarkusTest
class MachineValidationTest {

    @Test
    void createWithClientIdIsRejected() {
        given()
                .contentType("application/json")
                .body("{\"id\":1,\"location\":\"Terminal S Gate 3\",\"status\":\"ONLINE\"}")
                .when().post("/machines")
                .then()
                .statusCode(400)
                .body("error", containsString("id"));

        // The machine already holding that id is left as it was.
        given()
                .when().get("/machines/1")
                .then()
                .statusCode(200)
                .body("location", equalTo("Concourse A Gate 12"));
    }

    @Test
    void createWithoutBodyIsRejected() {
        given()
                .contentType("application/json")
                .when().post("/machines")
                .then()
                .statusCode(400);
    }

    @Test
    void createWithEmptyObjectIsRejected() {
        assertRejected("{}");
    }

    @Test
    void createWithoutLocationIsRejected() {
        assertRejected("{\"status\":\"ONLINE\"}");
        assertRejected("{\"location\":\"  \",\"status\":\"ONLINE\"}");
    }

    @Test
    void createWithoutStatusIsRejected() {
        assertRejected("{\"location\":\"Terminal S Gate 3\"}");
    }

    private static void assertRejected(String body) {
        given()
                .contentType("application/json")
                .body(body)
                .when().post("/machines")
                .then()
                .statusCode(400);
    }
}
