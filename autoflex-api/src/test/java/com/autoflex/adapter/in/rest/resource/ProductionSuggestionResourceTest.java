package com.autoflex.adapter.in.rest.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductionSuggestionResourceTest {

    @Test
    @Order(1)
    @DisplayName("GET /api/production/suggestion - should return empty when no data")
    void shouldReturnEmptyWhenNoCompositions() {
        given()
                .when()
                .get("/api/production/suggestion")
                .then()
                .statusCode(200)
                .body("grandTotal", notNullValue());
    }

    @Test
    @Order(2)
    @DisplayName("GET /api/production/suggestion - should calculate with data")
    void shouldCalculateWithData() {
        // Create expensive product
        var expensiveId = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Expensive Product", "value": 500.00}
                        """)
                .post("/api/products")
                .then().statusCode(201)
                .extract().body().jsonPath().getLong("id");

        // Create cheap product
        var cheapId = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Cheap Product", "value": 50.00}
                        """)
                .post("/api/products")
                .then().statusCode(201)
                .extract().body().jsonPath().getLong("id");

        // Create raw material with stock of 100
        var materialId = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Suggestion Material", "stockQuantity": 100}
                        """)
                .post("/api/raw-materials")
                .then().statusCode(201)
                .extract().body().jsonPath().getLong("id");

        // Expensive needs 10 units of material
        given()
                .contentType(ContentType.JSON)
                .body(String.format("""
                        {"rawMaterialId": %d, "quantityNeeded": 10}
                        """, materialId))
                .post("/api/products/" + expensiveId + "/raw-materials")
                .then().statusCode(201);

        // Cheap needs 5 units of material
        given()
                .contentType(ContentType.JSON)
                .body(String.format("""
                        {"rawMaterialId": %d, "quantityNeeded": 5}
                        """, materialId))
                .post("/api/products/" + cheapId + "/raw-materials")
                .then().statusCode(201);

        // Get suggestion - should prioritize Expensive (higher value)
        given()
                .when()
                .get("/api/production/suggestion")
                .then()
                .statusCode(200)
                .body("items.size()", greaterThanOrEqualTo(1))
                .body("items[0].productName", equalTo("Expensive Product"))
                .body("items[0].quantity", equalTo(10))
                .body("grandTotal", notNullValue());
    }
}
