package framework.specs;

import framework.config.ApiConfiguration;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class GroceryRequestSpecifications {
    private GroceryRequestSpecifications() {
    }

    public static RequestSpecification newRequest() {
        return new RequestSpecBuilder()
                .setBaseUri(ApiConfiguration.groceryBaseUri().toString())
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .build();
    }
}
