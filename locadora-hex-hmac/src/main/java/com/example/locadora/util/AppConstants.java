package com.example.locadora.util;

/**
 * Shared application constants to avoid duplicated string literals scattered through the code base.
 */
public final class AppConstants {

    private AppConstants() {
        // Utility class
    }

    public static final String HEADER_API_KEY = "X-API-Key";
    public static final String HEADER_SIGNATURE = "X-Signature";
    public static final String HEADER_TIMESTAMP = "X-Timestamp";

    public static final String ERROR_MISSING_HEADERS = "Missing or invalid HMAC headers.";
    public static final String ERROR_TIMESTAMP_OUTSIDE_WINDOW = "Timestamp outside allowed window.";
    public static final String ERROR_TIMESTAMP_INVALID = "Invalid timestamp.";
    public static final String ERROR_SIGNATURE_INVALID = "Invalid signature.";
    public static final String ERROR_HMAC_VALIDATION = "HMAC validation error.";

    public static final String SHA_256 = "SHA-256";
    public static final String HMAC_SHA_256 = "HmacSHA256";
    public static final String HEX_FORMAT = "%02x";
    public static final String CANONICAL_REQUEST_TEMPLATE = "%s\n%s\n%s\n%s";

    public static final String ACTUATOR_MATCHER = "/actuator/**";
}
