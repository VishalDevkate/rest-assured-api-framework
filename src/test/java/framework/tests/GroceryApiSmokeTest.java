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

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

@Epic("Grocery Store API")
@Feature("Read-only API smoke checks")
public class GroceryApiSmokeTest {
    private final GroceryApiClient api = new GroceryApiClient();

    @Test(groups = "smoke")
    @Story("API availability")
    public void statusEndpointReportsHealthy() {
        Response response = api.getStatus();

        assertEquals(response.statusCode(), 200);
        JsonObject body = JsonParser.parseString(response.asString()).getAsJsonObject();
        assertEquals(body.get("status").getAsString(), "UP");
        assertEquals(response.getContentType().split(";")[0], "application/json");
    }

    @Test(groups = "smoke")
    @Story("Product collection and resource")
    public void listedProductCanBeRetrievedById() {
        Response listResponse = api.getProducts();

        assertEquals(listResponse.statusCode(), 200);
        JsonArray products = JsonParser.parseString(listResponse.asString()).getAsJsonArray();
        assertFalse(products.isEmpty(), "Product list should not be empty");

        JsonObject listedProduct = products.get(0).getAsJsonObject();
        assertNotNull(listedProduct.get("id"), "Listed product should include an id");
        assertFalse(listedProduct.get("name").getAsString().isBlank(), "Listed product should include a name");

        long productId = listedProduct.get("id").getAsLong();
        Response itemResponse = api.getProduct(productId);

        assertEquals(itemResponse.statusCode(), 200);
        JsonObject item = JsonParser.parseString(itemResponse.asString()).getAsJsonObject();
        assertEquals(item.get("id").getAsLong(), productId);
        assertEquals(item.get("name").getAsString(), listedProduct.get("name").getAsString());
    }

    @Test(groups = "smoke")
    @Story("Unknown product handling")
    public void unknownProductReturnsNotFound() {
        Response response = api.getProduct(Long.MAX_VALUE);

        assertEquals(response.statusCode(), 404);
    }
}
