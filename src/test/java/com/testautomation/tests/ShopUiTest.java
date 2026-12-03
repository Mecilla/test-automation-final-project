package com.testautomation.tests;

import com.testautomation.pages.*;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@org.junit.jupiter.api.extension.ExtendWith(UiFailureEvidence.class)
@Tag("ui")
class ShopUiTest extends BaseUiTest {

    private LoginPage loginPage() {
        return new LoginPage(driver).open();
    }

    private ProductsPage products() {
        return loginPage().login();
    }

    @Test
    @DisplayName("Valid login opens product catalog")
    void validLogin() {
        assertFalse(products().productNames().isEmpty());
    }

    @Test
    @DisplayName("Incorrect password is rejected")
    void incorrectPassword() {
        LoginPage page = loginPage();
        page.submit(LoginPage.USER, "wrong_password");
        assertTrue(page.errorMessage().contains(
                "Username and password do not match"));
    }

    @Test
    @DisplayName("Locked user cannot log in")
    void lockedUser() {
        LoginPage page = loginPage();
        page.submit("locked_out_user", LoginPage.PASSWORD);
        assertTrue(page.errorMessage().contains("locked out"));
    }

    @Test
    @DisplayName("Username is required")
    void missingUsername() {
        LoginPage page = loginPage();
        page.submit("", LoginPage.PASSWORD);
        assertTrue(page.errorMessage().contains("Username is required"));
    }

    @Test
    @DisplayName("Password is required")
    void missingPassword() {
        LoginPage page = loginPage();
        page.submit(LoginPage.USER, "");
        assertTrue(page.errorMessage().contains("Password is required"));
    }

    @Test
    @DisplayName("Catalog displays product names and a positive price")
    void productInformation() {
        ProductsPage page = products();

        assertFalse(page.productNames().isEmpty());
        assertTrue(page.productNames().stream()
                .noneMatch(String::isBlank));
        assertTrue(page.firstPrice().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Product details match catalog information")
    void productDetails() {
        ProductsPage page = products();

        String name = page.firstName();
        BigDecimal price = page.firstPrice();

        ProductDetailsPage details = page.openFirstProduct();

        assertEquals(name, details.name());
        assertEquals(price, details.price());
    }

    @Test
    @DisplayName("Adding product updates cart badge")
    void addProduct() {
        ProductsPage page = products();
        page.addFirstProduct();

        assertEquals(1, page.cartCount());
    }

    @Test
    @DisplayName("Removing product clears cart badge")
    void removeProduct() {
        ProductsPage page = products();
        page.addFirstProduct();

        assertEquals(1, page.cartCount());

        page.removeFirstProduct();
        assertTrue(page.cartIsEmpty());
    }

    @Test
    @DisplayName("Checkout validates customer information")
    void checkoutValidation() {
        ProductsPage page = products();
        page.addFirstProduct();

        CheckoutPage checkout = page.openCart().checkout();
        checkout.submitInformation("", "Tester", "1111");

        assertTrue(checkout.errorMessage()
                .contains("First Name is required"));
    }

    @Test
    @Tag("e2e")
    @DisplayName("E2E: Login, product details and cart")
    void productToCartFlow() {
        ProductsPage page = products();

        String name = page.firstName();
        BigDecimal price = page.firstPrice();

        ProductDetailsPage details = page.openFirstProduct();
        assertEquals(name, details.name());

        details.addToCart();

        CartPage cart = details.openCart();

        assertEquals(List.of(name), cart.productNames());
        assertEquals(price, cart.firstPrice());

        cart.removeProduct();
        assertTrue(cart.isEmpty());
    }

    @Test
    @Tag("e2e")
    @DisplayName("E2E: Complete checkout journey")
    void completeCheckoutFlow() {
        ProductsPage page = products();

        String name = page.firstName();
        page.addFirstProduct();

        CartPage cart = page.openCart();
        assertEquals(List.of(name), cart.productNames());

        CheckoutPage checkout = cart.checkout();
        checkout.submitInformation("Demo", "Tester", "1111");

        assertEquals(List.of(name), checkout.reviewProducts());
        assertTrue(checkout.finishOrder()
                .contains("Thank you for your order"));
    }
}

