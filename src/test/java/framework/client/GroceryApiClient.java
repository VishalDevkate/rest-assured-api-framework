package framework.client;

import framework.specs.GroceryRequestSpecifications;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class GroceryApiClient {
    @Step("Check Grocery API status")
    public Response getStatus() {
        return given().spec(GroceryRequestSpecifications.newRequest())
                .when()
                .get("/status");
    }

    @Step("List products")
    public Response getProducts() {
        return given().spec(GroceryRequestSpecifications.newRequest())
                .when()
                .get("/products");
    }

    @Step("Get product details")
    public Response getProduct(long productId) {
        return given().spec(GroceryRequestSpecifications.newRequest())
                .when()
                .get("/products/{productId}", productId);
    }

    @Step("Register a Grocery API client")
    public Response registerClient(String clientEmail) {
        return given().spec(GroceryRequestSpecifications.newRequest())
                .body(Map.of("clientName", "REST Assured Framework", "clientEmail", clientEmail))
                .when()
                .post("/api-clients");
    }

    @Step("Create a cart")
    public Response createCart() {
        return given().spec(GroceryRequestSpecifications.newRequest())
                .when()
                .post("/carts");
    }

    @Step("Add product to cart")
    public Response addItemToCart(String cartId, long productId) {
        return given().spec(GroceryRequestSpecifications.newRequest())
                .body(Map.of("productId", productId))
                .when()
                .post("/carts/{cartId}/items", cartId);
    }

    @Step("Create an order")
    public Response createOrder(String accessToken, String cartId) {
        return given().spec(GroceryRequestSpecifications.newRequest())
                .auth()
                .oauth2(accessToken)
                .body(Map.of("cartId", cartId, "customerName", "REST Assured Framework"))
                .when()
                .post("/orders");
    }

    @Step("Delete an order")
    public Response deleteOrder(String accessToken, String orderId) {
        return given().spec(GroceryRequestSpecifications.newRequest())
                .auth()
                .oauth2(accessToken)
                .when()
                .delete("/orders/{orderId}", orderId);
    }
}
