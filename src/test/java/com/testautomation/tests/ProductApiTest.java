package com.testautomation.tests;

import com.google.gson.Gson;
import com.testautomation.config.Config;
import com.testautomation.pojos.Product;
import com.testautomation.services.ProductService;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
public class ProductApiTest {

    private static ProductService products;

    private static String productId() {
        return Config.get("test.productId");
    }

    @BeforeAll
    static void init() {
        products = new ProductService();
    }

    @Test
    @DisplayName("List all products")
    void get_all_products_ok() {

        Response res = products.getAllProducts();

        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.contentType())
            .contains(ContentType.JSON.toString());
        assertThat(res.jsonPath().getList("$")).isNotEmpty();
    }

    @Test
    @DisplayName("Find product by ID")
    void get_product_by_id_ok() {

        Response res = products.getProduct(productId());

        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.jsonPath().getString("productId"))
            .isEqualTo(productId());
    }

    @Test
    @DisplayName("Verify product inventory")
    void get_inventory_for_product_ok() {

        Response res = products.getInventory(productId());

        assertThat(res.statusCode()).isEqualTo(200);

        assertThat(res.jsonPath().getString("productId"))
            .isEqualTo(productId());

        int total = res.jsonPath().getInt("totalStock");
        int reserved = res.jsonPath().getInt("reservedQuantity");
        int available = res.jsonPath().getInt("availableQuantity");

        assertThat(available).isEqualTo(total - reserved);
    }

    @Test
    @DisplayName("Map product response to POJO")
    void get_product_maps_to_pojo_with_all_fields() {

        Response res = products.getProduct(productId());

        assertThat(res.statusCode()).isEqualTo(200);

        Product p = new Gson().fromJson(
            res.asString(), Product.class);

        assertThat(p).isNotNull();
        assertThat(p.getProductId()).isEqualTo(productId());
        assertThat(p.getName()).isNotBlank();
        assertThat(p.getCategory()).isNotBlank();
        assertThat(p.getPrice()).isNotNull();
        assertThat(p.getStockQuantity()).isNotNull();
        assertThat(p.getReservedQuantity()).isNotNull();
        assertThat(p.getAvailableQuantity()).isNotNull();
    }
}