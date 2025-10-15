package com.example.locadora.config;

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
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.Duration;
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

        String apiKey = request.getHeader("X-API-Key");
        String signature = request.getHeader("X-Signature");
        String ts = request.getHeader("X-Timestamp");

        if (apiKey == null || signature == null || ts == null || keys == null || !keys.containsKey(apiKey)) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Missing or invalid HMAC headers.");
            return;
        }

        try {
            long epoch = Long.parseLong(ts);
            long now = Instant.now().getEpochSecond();
            if (Math.abs(now - epoch) > ALLOWED_SKEW.getSeconds()) {
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "Timestamp outside allowed window.");
                return;
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid timestamp.");
            return;
        }

        try {
            String secret = keys.get(apiKey);
            byte[] bodyBytes = request.getInputStream().readAllBytes();
            String bodyHash = sha256Hex(bodyBytes);
            String canonical = request.getMethod() + "\n" + request.getRequestURI() + "\n" + ts + "\n" + bodyHash;
            String calc = hmacSha256Hex(secret, canonical);
            if (!calc.equalsIgnoreCase(signature)) {
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid signature.");
                return;
            }
            // Wrap request with cached body so controllers can read it
            CachedBodyHttpServletRequest wrapped = new CachedBodyHttpServletRequest(request, bodyBytes);
            filterChain.doFilter(wrapped, response);
        } catch (Exception e) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "HMAC validation error.");
        }
    }

    private static String sha256Hex(byte[] bytes) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] dig = md.digest(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : dig) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static String hmacSha256Hex(String secret, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : raw) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
