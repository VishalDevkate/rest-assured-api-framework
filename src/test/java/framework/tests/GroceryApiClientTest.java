package framework.tests;

import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import framework.client.GroceryApiClient;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

import static org.testng.Assert.assertEquals;

public class GroceryApiClientTest {
    private static final String BASE_URI_PROPERTY = "grocery.api.baseUrl";

    private final GroceryApiClient api = new GroceryApiClient();

    @Test(groups = "unit")
    public void statusRequestUsesConfiguredBaseUriAndPath() throws Exception {
        withStubServer(() -> {
            Response response = api.getStatus();

            assertEquals(response.statusCode(), 200);
            assertEquals(JsonParser.parseString(response.asString()).getAsJsonObject().get("status").getAsString(), "UP");
        });
    }

    @Test(groups = "unit")
    public void productRequestUsesPathParameter() throws Exception {
        withStubServer(() -> {
            Response response = api.getProduct(42);

            assertEquals(response.statusCode(), 200);
            assertEquals(JsonParser.parseString(response.asString()).getAsJsonObject().get("id").getAsInt(), 42);
        });
    }

    @Test(groups = "unit")
    public void unknownPathPreservesNotFoundResponse() throws Exception {
        withStubServer(() -> {
            Response response = api.getProduct(404);

            assertEquals(response.statusCode(), 404);
        });
    }

    private void withStubServer(CheckedAction action) throws Exception {
        String previousBaseUri = System.getProperty(BASE_URI_PROPERTY);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            int status = 200;
            String body;
            if ("/status".equals(path)) {
                body = "{\"status\":\"UP\"}";
            } else if ("/products/42".equals(path)) {
                body = "{\"id\":42,\"name\":\"Stub product\"}";
            } else {
                status = 404;
                body = "{\"error\":\"not found\"}";
            }

            byte[] response = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, response.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(response);
            }
        });

        try {
            server.start();
            System.setProperty(BASE_URI_PROPERTY, "http://127.0.0.1:" + server.getAddress().getPort());
            action.execute();
        } finally {
            server.stop(0);
            if (previousBaseUri == null) {
                System.clearProperty(BASE_URI_PROPERTY);
            } else {
                System.setProperty(BASE_URI_PROPERTY, previousBaseUri);
            }
        }
    }

    @FunctionalInterface
    private interface CheckedAction {
        void execute() throws Exception;
    }
}
