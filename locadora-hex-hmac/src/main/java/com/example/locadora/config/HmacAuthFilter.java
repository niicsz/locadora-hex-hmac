package com.example.locadora.config;

import com.example.locadora.util.AppConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@Component
public class HmacAuthFilter extends OncePerRequestFilter {

    private final Map<String, String> keys;
    private static final Duration ALLOWED_SKEW = Duration.ofMinutes(5);

    public HmacAuthFilter(@Value("#{${security.hmac.keys}}") Map<String,String> keys) {
        this.keys = keys;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String apiKey = request.getHeader(AppConstants.HEADER_API_KEY);
        String signature = request.getHeader(AppConstants.HEADER_SIGNATURE);
        String ts = request.getHeader(AppConstants.HEADER_TIMESTAMP);

        if (apiKey == null || signature == null || ts == null || keys == null || !keys.containsKey(apiKey)) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), AppConstants.ERROR_MISSING_HEADERS);
            return;
        }

        try {
            long epoch = Long.parseLong(ts);
            long now = Instant.now().getEpochSecond();
            if (Math.abs(now - epoch) > ALLOWED_SKEW.getSeconds()) {
                response.sendError(HttpStatus.UNAUTHORIZED.value(), AppConstants.ERROR_TIMESTAMP_OUTSIDE_WINDOW);
                return;
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), AppConstants.ERROR_TIMESTAMP_INVALID);
            return;
        }

        try {
            String secret = keys.get(apiKey);
            byte[] bodyBytes = request.getInputStream().readAllBytes();
            String bodyHash = sha256Hex(bodyBytes);
            String canonical = String.format(AppConstants.CANONICAL_REQUEST_TEMPLATE,
                    request.getMethod(), request.getRequestURI(), ts, bodyHash);
            String calc = hmacSha256Hex(secret, canonical);
            if (!calc.equalsIgnoreCase(signature)) {
                response.sendError(HttpStatus.UNAUTHORIZED.value(), AppConstants.ERROR_SIGNATURE_INVALID);
                return;
            }
            // Wrap request with cached body so controllers can read it
            CachedBodyHttpServletRequest wrapped = new CachedBodyHttpServletRequest(request, bodyBytes);
            filterChain.doFilter(wrapped, response);
        } catch (Exception e) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), AppConstants.ERROR_HMAC_VALIDATION);
        }
    }

    private static String sha256Hex(byte[] bytes) throws Exception {
        MessageDigest md = MessageDigest.getInstance(AppConstants.SHA_256);
        byte[] dig = md.digest(bytes);
        return toHex(dig);
    }

    private static String hmacSha256Hex(String secret, String data) throws Exception {
        Mac mac = Mac.getInstance(AppConstants.HMAC_SHA_256);
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), AppConstants.HMAC_SHA_256));
        byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return toHex(raw);
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(AppConstants.HEX_FORMAT, b));
        }
        return sb.toString();
    }
}
