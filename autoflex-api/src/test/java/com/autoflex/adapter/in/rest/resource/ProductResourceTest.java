package com.autoflex.adapter.in.rest.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductResourceTest {

    @Test
    @Order(1)
    @DisplayName("POST /api/products - should create product")
    void shouldCreateProduct() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Premium Package", "value": 250.00}
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .body("name", equalTo("Premium Package"))
                .body("value", equalTo(250.00F))
                .body("id", notNullValue());
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/products - should reject invalid product (blank name)")
    void shouldRejectBlankName() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "", "value": 100.00}
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/products - should reject negative value")
    void shouldRejectNegativeValue() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Test", "value": -10.00}
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/products - should return all products")
    void shouldReturnAll() {
        given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @Order(5)
    @DisplayName("GET /api/products/{id} - should return product by id")
    void shouldReturnById() {
        // First create to get a known ID
        var id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Find Me", "value": 75.00}
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .extract().body().jsonPath().getLong("id");

        given()
                .when()
                .get("/api/products/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Find Me"))
                .body("id", equalTo((int) id));
    }

    @Test
    @Order(6)
    @DisplayName("GET /api/products/99999 - should return 404")
    void shouldReturn404WhenNotFound() {
        given()
                .when()
                .get("/api/products/99999")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(7)
    @DisplayName("PUT /api/products/{id} - should update product")
    void shouldUpdateProduct() {
        var id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Old Name", "value": 50.00}
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .extract().body().jsonPath().getLong("id");

        given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "New Name", "value": 99.99}
                        """)
                .when()
                .put("/api/products/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("New Name"))
                .body("value", equalTo(99.99F));
    }

    @Test
    @Order(8)
    @DisplayName("DELETE /api/products/{id} - should delete product")
    void shouldDeleteProduct() {
        var id = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "To Delete", "value": 10.00}
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .extract().body().jsonPath().getLong("id");

        given()
                .when()
                .delete("/api/products/" + id)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/api/products/" + id)
                .then()
                .statusCode(404);
    }
}
