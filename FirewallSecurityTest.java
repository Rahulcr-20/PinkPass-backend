package com.hostelease.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class FirewallSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Firewall allows clean legitimate API requests with active security headers")
    void testCleanRequestAllowed() throws Exception {
        mockMvc.perform(get("/api/outpasses")
                .header("User-Agent", "Mozilla/5.0 Chrome/120.0"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Firewall-Protection", "PinkPass-WAF-Active"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    @DisplayName("Firewall blocks SQL Injection attack payloads in query string with HTTP 403")
    void testSqlInjectionBlocked() throws Exception {
        mockMvc.perform(get("/api/outpasses?status=' OR '1'='1")
                .header("User-Agent", "Mozilla/5.0"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Firewall Blocked"))
                .andExpect(jsonPath("$.message", containsString("SQL injection")));
    }

    @Test
    @DisplayName("Firewall blocks UNION SELECT SQL injection attempt")
    void testUnionSelectBlocked() throws Exception {
        mockMvc.perform(get("/api/outpasses?regNo=UNION SELECT * FROM user_account")
                .header("User-Agent", "Mozilla/5.0"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Firewall Blocked"));
    }

    @Test
    @DisplayName("Firewall blocks XSS script tags in query string with HTTP 403")
    void testXssAttackBlocked() throws Exception {
        mockMvc.perform(get("/api/outpasses?status=<script>alert('pwned')</script>")
                .header("User-Agent", "Mozilla/5.0"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Firewall Blocked"))
                .andExpect(jsonPath("$.message", containsString("Cross-site scripting (XSS)")));
    }

    @Test
    @DisplayName("Firewall blocks known automated vulnerability scanners (sqlmap User-Agent)")
    void testMaliciousUserAgentBlocked() throws Exception {
        mockMvc.perform(get("/api/outpasses")
                .header("User-Agent", "sqlmap/1.6.4#stable (https://sqlmap.org)"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Firewall Blocked"))
                .andExpect(jsonPath("$.message", containsString("Automated vulnerability scanning tool blocked")));
    }

    @Test
    @DisplayName("Firewall blocks Nikto web vulnerability scanner")
    void testNiktoScannerBlocked() throws Exception {
        mockMvc.perform(get("/api/outpasses")
                .header("User-Agent", "Mozilla/5.00 (Nikto/2.1.6)"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Firewall Blocked"));
    }
}
