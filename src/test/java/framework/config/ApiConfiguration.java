package framework.config;

import java.net.URI;
import java.util.Locale;

public final class ApiConfiguration {
    private static final String DEFAULT_GROCERY_BASE_URI = "https://simple-grocery-store-api.click";
    private static final String BASE_URI_PROPERTY = "grocery.api.baseUrl";
    private static final String BASE_URI_ENVIRONMENT_VARIABLE = "GROCERY_API_BASE_URL";

    private ApiConfiguration() {
    }

    public static URI groceryBaseUri() {
        String configuredUri = System.getProperty(BASE_URI_PROPERTY);
        if (configuredUri == null || configuredUri.isBlank()) {
            configuredUri = System.getenv(BASE_URI_ENVIRONMENT_VARIABLE);
        }
        if (configuredUri == null || configuredUri.isBlank()) {
            configuredUri = DEFAULT_GROCERY_BASE_URI;
        }

        URI uri = URI.create(configuredUri.trim());
        String scheme = uri.getScheme();
        if (uri.getHost() == null
                || scheme == null
                || !(scheme.toLowerCase(Locale.ROOT).equals("http")
                || scheme.toLowerCase(Locale.ROOT).equals("https"))
                || uri.getUserInfo() != null
                || uri.getRawQuery() != null
                || uri.getRawFragment() != null) {
            throw new IllegalArgumentException(
                    "Grocery API base URI must be an absolute HTTP(S) URI without credentials, query, or fragment");
        }
        return URI.create(uri.toString().replaceAll("/+$", ""));
    }
}
