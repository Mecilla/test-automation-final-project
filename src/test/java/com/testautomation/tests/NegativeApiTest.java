package com.testautomation.tests;

import com.testautomation.helpers.RequestSpecFactory;
import com.testautomation.services.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

@Tag("api")
class NegativeApiTest {

    private final ProductService products = new ProductService();

    @Test
    @DisplayName("Unknown product returns 404")
    void unknownProductReturns404() {
        var response = products.getProduct("nonexistent-product");

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.asString()).isEmpty();
    }

    @Test
    @DisplayName("Unknown product inventory returns 404")
    void unknownInventoryReturns404() {
        var response = products.getInventory("nonexistent-product");

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.asString()).isEmpty();
    }

    @Test
    @DisplayName("Unknown order returns 404")
    void unknownOrderReturns404() {
        given()
            .spec(RequestSpecFactory.jsonSpec())
        .when()
            .get("/orders/{orderId}", "nonexistent-order")
        .then()
            .statusCode(404)
            .body("success", equalTo(false))
            .body("code", equalTo("ORDER_NOT_FOUND"))
            .body("data.orderId", equalTo("nonexistent-order"));
    }
}