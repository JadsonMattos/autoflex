package com.autoflex.adapter.in.rest.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductRawMaterialResourceTest {

    private static long productId;
    private static long rawMaterialId;
    private static long associationId;

    @Test
    @Order(1)
    @DisplayName("Setup: create product and raw material")
    void setupData() {
        productId = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Integration Product", "value": 150.00}
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .extract().body().jsonPath().getLong("id");

        rawMaterialId = given()
                .contentType(ContentType.JSON)
                .body("""
                        {"name": "Integration Material", "stockQuantity": 1000}
                        """)
                .when()
                .post("/api/raw-materials")
                .then()
                .statusCode(201)
                .extract().body().jsonPath().getLong("id");
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/products/{id}/raw-materials - should associate")
    void shouldAssociateRawMaterial() {
        associationId = given()
                .contentType(ContentType.JSON)
                .body(String.format("""
                        {"rawMaterialId": %d, "quantityNeeded": 25.5}
                        """, rawMaterialId))
                .when()
                .post("/api/products/" + productId + "/raw-materials")
                .then()
                .statusCode(201)
                .body("productId", equalTo((int) productId))
                .body("rawMaterialId", equalTo((int) rawMaterialId))
                .body("quantityNeeded", equalTo(25.5F))
                .extract().body().jsonPath().getLong("id");
    }

    @Test
    @Order(3)
    @DisplayName("POST - should reject duplicate association")
    void shouldRejectDuplicate() {
        given()
                .contentType(ContentType.JSON)
                .body(String.format("""
                        {"rawMaterialId": %d, "quantityNeeded": 10}
                        """, rawMaterialId))
                .when()
                .post("/api/products/" + productId + "/raw-materials")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/products/{id}/raw-materials - should list compositions")
    void shouldListCompositions() {
        given()
                .when()
                .get("/api/products/" + productId + "/raw-materials")
                .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].rawMaterialId", equalTo((int) rawMaterialId));
    }

    @Test
    @Order(5)
    @DisplayName("PUT - should update quantity")
    void shouldUpdateQuantity() {
        given()
                .contentType(ContentType.JSON)
                .body(String.format("""
                        {"rawMaterialId": %d, "quantityNeeded": 50}
                        """, rawMaterialId))
                .when()
                .put("/api/products/" + productId + "/raw-materials/" + associationId)
                .then()
                .statusCode(200)
                .body("quantityNeeded", equalTo(50));
    }

    @Test
    @Order(6)
    @DisplayName("DELETE - should remove association")
    void shouldRemoveAssociation() {
        given()
                .when()
                .delete("/api/products/" + productId + "/raw-materials/" + associationId)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/api/products/" + productId + "/raw-materials")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }
}
