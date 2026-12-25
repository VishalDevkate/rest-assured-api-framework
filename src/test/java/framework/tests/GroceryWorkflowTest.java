package framework.tests;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import framework.client.GroceryApiClient;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

@Epic("Grocery Store API")
@Feature("Stateful order workflow")
public class GroceryWorkflowTest {
    private final GroceryApiClient api = new GroceryApiClient();

    @Test(groups = "integration")
    @Story("Register client, create order, and clean it up")
    public void createsAndDeletesOrder() {
        String clientEmail = "rest-assured-" + UUID.randomUUID() + "@example.test";
        Response registration = api.registerClient(clientEmail);
        assertEquals(registration.statusCode(), 201);
        String accessToken = JsonParser.parseString(registration.asString())
                .getAsJsonObject()
                .get("accessToken")
                .getAsString();
        assertNotNull(accessToken, "Client registration should return an access token");
        assertFalse(accessToken.isBlank(), "Access token should not be blank");

        Response productResponse = api.getProducts();
        assertEquals(productResponse.statusCode(), 200);
        JsonArray products = JsonParser.parseString(productResponse.asString()).getAsJsonArray();
        JsonObject availableProduct = null;
        for (var product : products) {
            JsonObject candidate = product.getAsJsonObject();
            if (candidate.has("in-stock") && candidate.get("in-stock").getAsBoolean()) {
                availableProduct = candidate;
                break;
            }
        }
        if (availableProduct == null) {
            throw new AssertionError("The API returned no in-stock products");
        }
        long productId = availableProduct.get("id").getAsLong();

        Response cartResponse = api.createCart();
        assertEquals(cartResponse.statusCode(), 201);
        String cartId = JsonParser.parseString(cartResponse.asString())
                .getAsJsonObject()
                .get("cartId")
                .getAsString();
        assertNotNull(cartId, "Cart creation should return a cart id");
        assertFalse(cartId.isBlank(), "Cart id should not be blank");

        Response itemResponse = api.addItemToCart(cartId, productId);
        assertEquals(itemResponse.statusCode(), 201);

        Response orderResponse = api.createOrder(accessToken, cartId);
        assertEquals(orderResponse.statusCode(), 201);
        String orderId = JsonParser.parseString(orderResponse.asString())
                .getAsJsonObject()
                .get("orderId")
                .getAsString();
        assertNotNull(orderId, "Order creation should return an order id");
        assertFalse(orderId.isBlank(), "Order id should not be blank");

        Response deletion = api.deleteOrder(accessToken, orderId);
        assertEquals(deletion.statusCode(), 204, "Created order should be cleaned up");
    }
}
