package it.io.github.hstefanov1.inspectorgadget;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class HealthCheckIT {

    @Test
    void getLivenessAndReadiness() {
        given()
            .when()
            .get("/q/health")
            .then()
            .statusCode(200)
            .body("status", equalTo("UP"));
    }
}
