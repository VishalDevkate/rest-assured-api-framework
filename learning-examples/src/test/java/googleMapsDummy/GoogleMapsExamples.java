package googleMapsDummy;

public final class GoogleMapsExamples {
    private GoogleMapsExamples() {
    }

    public static String googleMapsApiKey() {
        String apiKey = System.getenv("GOOGLE_MAPS_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Set GOOGLE_MAPS_API_KEY before running a Google Maps learning example");
        }
        return apiKey;
    }
}
