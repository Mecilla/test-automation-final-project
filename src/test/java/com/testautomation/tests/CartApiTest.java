package com.testautomation.tests;

import com.testautomation.helpers.RequestSpecFactory;
import com.testautomation.services.ProductService;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.hamcrest.Matchers.equalTo;

@Tag("api")
class CartApiTest {

    private String userId;
    private String itemId;

    @BeforeEach
    void setUp() {
        userId = "test-" + UUID.randomUUID();
    }

    @AfterEach
    void cleanUp() {
        if (itemId != null) {
            request()
                .delete("/cart/{userId}/items/{itemId}",
                    userId, itemId)
                .then()
                .statusCode(200);
        }
    }

    private RequestSpecification request() {
        return given().spec(RequestSpecFactory.jsonSpec());
    }

    private Response success(Response response) {
        response.then()
            .statusCode(200)
            .body("success", equalTo(true));

        return response;
    }

    private void addItem(String productId, int quantity) {
        Response response = success(
            request()
                .body(Map.of(
                    "productId", productId,
                    "quantity", quantity))
                .post("/cart/{userId}/items", userId)
        );

        itemId = response.jsonPath().getString("data.itemId");

        assertThat(itemId).isNotBlank();
        assertThat(response.jsonPath().getInt("data.quantity"))
            .isEqualTo(quantity);
    }

    private Response getCart() {
        return success(
            request().get("/cart/{userId}", userId)
        );
    }

    @Test
    @DisplayName("Cart item CRUD operations")
    void cartItemCrud() {

        // Create
        addItem("laptop1", 1);

        // Read
        Response cart = getCart();

        assertThat(cart.jsonPath().getList("data.items"))
            .hasSize(1);

        assertThat(cart.jsonPath().getString(
            "data.items[0].productId"))
            .isEqualTo("laptop1");

        assertThat(cart.jsonPath().getInt(
            "data.items[0].quantity"))
            .isEqualTo(1);

        // Update
        success(
            request()
                .body(Map.of("quantity", 2))
                .put("/cart/{userId}/items/{itemId}",
                    userId, itemId)
        );

        assertThat(getCart().jsonPath().getInt(
            "data.items[0].quantity"))
            .isEqualTo(2);

        // Delete
        success(
            request()
                .delete("/cart/{userId}/items/{itemId}",
                    userId, itemId)
        );

        itemId = null;

        assertThat(getCart().jsonPath().getList("data.items"))
            .isEmpty();
    }

    @Test
    @DisplayName("Product selection to cart price calculation")
    void calculateCartPrice() {

        ProductService products = new ProductService();
        Response product = products.getProduct("monitor1");

        product.then().statusCode(200);

        double unitPrice = product.jsonPath().getDouble("price");

        addItem("monitor1", 2);

        Response calculated = success(
            request().post("/cart/{userId}/calculate", userId)
        );

        double subtotal = calculated.jsonPath()
            .getDouble("data.subtotal");

        double tax = calculated.jsonPath()
            .getDouble("data.tax");

        double total = calculated.jsonPath()
            .getDouble("data.total");

        assertThat(subtotal)
            .isCloseTo(unitPrice * 2, within(0.001));

        assertThat(tax).isPositive();

        assertThat(total)
            .isCloseTo(subtotal + tax, within(0.001));
    }
}