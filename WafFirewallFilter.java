package com.hostelease.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Web Application Firewall (WAF) Filter
 * Inspects incoming requests for SQL injection, XSS payloads, directory traversal,
 * malicious user agents, and applies client request rate limiting.
 */
@Component
public class WafFirewallFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(WafFirewallFilter.class);

    // Malicious patterns
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
            "(?i)(--|/\\*|\\*/|\\b(UNION\\s+(ALL\\s+)?SELECT|DROP\\s+TABLE|ALTER\\s+TABLE|DELETE\\s+FROM|INSERT\\s+INTO|EXEC(\\s+|\\()|XP_CMDSHELL|SLEEP\\s*\\(|BENCHMARK\\s*\\()|['\"]?\\s*OR\\s+['\"]?1['\"]?\\s*=\\s*['\"]?1|'\\s*(OR|AND)\\s+)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern XSS_PATTERN = Pattern.compile(
            "(?i)(<script\\b|javascript:|vbscript:|onload\\s*=|onerror\\s*=|onclick\\s*=|alert\\s*\\()",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PATH_TRAVERSAL_PATTERN = Pattern.compile(
            "(\\.\\./|\\.\\.\\\\|%2e%2e|/etc/(passwd|shadow)|/proc/self|WEB-INF|META-INF)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern MALICIOUS_USER_AGENT = Pattern.compile(
            "(?i)(sqlmap|nikto|acunetix|nessus|masscan|zgrab|nmap|dirbuster|wpscan)",
            Pattern.CASE_INSENSITIVE
    );

    // Rate Limiter: Max 200 requests per minute per IP
    private static final int MAX_REQUESTS_PER_MINUTE = 200;
    private final Map<String, IpRequestTracker> rateLimitMap = new ConcurrentHashMap<>();

    private static class IpRequestTracker {
        long windowStart = System.currentTimeMillis();
        int count = 0;

        synchronized boolean allowRequest() {
            long now = System.currentTimeMillis();
            if (now - windowStart > 60_000) {
                windowStart = now;
                count = 1;
                return true;
            }
            count++;
            return count <= MAX_REQUESTS_PER_MINUTE;
        }
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String clientIp = getClientIp(request);
        String requestUri = request.getRequestURI();
        String queryString = request.getQueryString();
        String userAgent = request.getHeader("User-Agent");

        // 1. Rate Limiting Check
        IpRequestTracker tracker = rateLimitMap.computeIfAbsent(clientIp, k -> new IpRequestTracker());
        if (!tracker.allowRequest()) {
            log.warn("[FIREWALL RATE-LIMIT] Too many requests from IP: {} for path: {}", clientIp, requestUri);
            blockRequest(response, HttpStatus.TOO_MANY_REQUESTS, "Firewall Rate Limit Exceeded. Please slow down.");
            return;
        }

        // 2. Malicious User Agent Check
        if (userAgent != null && MALICIOUS_USER_AGENT.matcher(userAgent).find()) {
            log.warn("[FIREWALL BLOCKED] Malicious User-Agent detected: {} from IP: {}", userAgent, clientIp);
            blockRequest(response, HttpStatus.FORBIDDEN, "Firewall Alert: Automated vulnerability scanning tool blocked.");
            return;
        }

        // 3. Path Traversal Check
        String decodedUri = decodeSafely(requestUri);
        if (PATH_TRAVERSAL_PATTERN.matcher(decodedUri).find()) {
            log.warn("[FIREWALL BLOCKED] Path traversal attempt: {} from IP: {}", requestUri, clientIp);
            blockRequest(response, HttpStatus.FORBIDDEN, "Firewall Alert: Illegal path traversal detected.");
            return;
        }

        // 4. Query String Inspection for XSS / SQLi
        if (queryString != null && !queryString.isBlank()) {
            String decodedQuery = decodeSafely(queryString);
            if (XSS_PATTERN.matcher(decodedQuery).find()) {
                log.warn("[FIREWALL BLOCKED] XSS attack detected in query string: {} from IP: {}", queryString, clientIp);
                blockRequest(response, HttpStatus.FORBIDDEN, "Firewall Alert: Cross-site scripting (XSS) payload detected in query parameters.");
                return;
            }
            if (SQL_INJECTION_PATTERN.matcher(decodedQuery).find()) {
                log.warn("[FIREWALL BLOCKED] SQL Injection detected in query string: {} from IP: {}", queryString, clientIp);
                blockRequest(response, HttpStatus.FORBIDDEN, "Firewall Alert: Malicious SQL injection sequence detected in query parameters.");
                return;
            }
        }

        // 5. Parameter values inspection
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String[] values = request.getParameterValues(paramName);
            if (values != null) {
                for (String val : values) {
                    if (val != null && !val.isBlank()) {
                        String decodedVal = decodeSafely(val);
                        if (XSS_PATTERN.matcher(decodedVal).find()) {
                            log.warn("[FIREWALL BLOCKED] XSS detected in parameter '{}': {} from IP: {}", paramName, val, clientIp);
                            blockRequest(response, HttpStatus.FORBIDDEN, "Firewall Alert: Cross-site scripting (XSS) payload detected.");
                            return;
                        }
                        if (SQL_INJECTION_PATTERN.matcher(decodedVal).find()) {
                            log.warn("[FIREWALL BLOCKED] SQL Injection detected in parameter '{}': {} from IP: {}", paramName, val, clientIp);
                            blockRequest(response, HttpStatus.FORBIDDEN, "Firewall Alert: Malicious SQL injection sequence detected.");
                            return;
                        }
                    }
                }
            }
        }

        // 6. Append Enhanced Security Headers to Response
        response.setHeader("X-Firewall-Protection", "PinkPass-WAF-Active");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("X-XSS-Protection", "1; mode=block");

        filterChain.doFilter(request, response);
    }

    private void blockRequest(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("X-Firewall-Protection", "PinkPass-WAF-Active");
        response.setHeader("X-Content-Type-Options", "nosniff");

        String json = String.format("{\"status\":%d,\"error\":\"Firewall Blocked\",\"message\":\"%s\"}", status.value(), message);
        response.getWriter().write(json);
        response.getWriter().flush();
    }

    private String decodeSafely(String input) {
        if (input == null) return "";
        try {
            return URLDecoder.decode(input, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return input;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) {
            return xf.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }
}
