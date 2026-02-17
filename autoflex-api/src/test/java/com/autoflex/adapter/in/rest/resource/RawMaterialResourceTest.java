package com.autoflex.adapter.in.rest.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RawMaterialResourceTest {

    @Test
    @Order(1)
    @DisplayName("POST /api/raw-materials - should create raw material")
    void shouldCreateRawMaterial() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "LDPE Resin", "stockQuantity": 5000}
                        """)
                .when()
                .post("/api/raw-materials")
                .then()
                .statusCode(201)
                .body("name", equalTo("LDPE Resin"))
                .body("stockQuantity", equalTo(5000))
                .body("id", notNullValue());
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/raw-materials - should reject blank name")
    void shouldRejectBlankName() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "", "stockQuantity": 100}
                        """)
                .when()
                .post("/api/raw-materials")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/raw-materials - should reject negative stock")
    void shouldRejectNegativeStock() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Test", "stockQuantity": -10}
                        """)
                .when()
                .post("/api/raw-materials")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/raw-materials - should return all")
    void shouldReturnAll() {
        given()
                .when()
                .get("/api/raw-materials")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @Order(5)
    @DisplayName("GET /api/raw-materials/{id} - should return by id")
    void shouldReturnById() {
        var id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Ink Pigment", "stockQuantity": 300}
                        """)
                .when()
                .post("/api/raw-materials")
                .then()
                .statusCode(201)
                .extract().body().jsonPath().getLong("id");

        given()
                .when()
                .get("/api/raw-materials/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Ink Pigment"));
    }

    @Test
    @Order(6)
    @DisplayName("GET /api/raw-materials/99999 - should return 404")
    void shouldReturn404WhenNotFound() {
        given()
                .when()
                .get("/api/raw-materials/99999")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(7)
    @DisplayName("PUT /api/raw-materials/{id} - should update")
    void shouldUpdate() {
        var id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Old Material", "stockQuantity": 100}
                        """)
                .when()
                .post("/api/raw-materials")
                .then()
                .statusCode(201)
                .extract().body().jsonPath().getLong("id");

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Updated Material", "stockQuantity": 999}
                        """)
                .when()
                .put("/api/raw-materials/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Updated Material"))
                .body("stockQuantity", equalTo(999));
    }

    @Test
    @Order(8)
    @DisplayName("DELETE /api/raw-materials/{id} - should delete")
    void shouldDelete() {
        var id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "To Delete", "stockQuantity": 50}
                        """)
                .when()
                .post("/api/raw-materials")
                .then()
                .statusCode(201)
                .extract().body().jsonPath().getLong("id");

        given()
                .when()
                .delete("/api/raw-materials/" + id)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/api/raw-materials/" + id)
                .then()
                .statusCode(404);
    }
}
