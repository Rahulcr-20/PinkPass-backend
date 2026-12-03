package com.hostelease.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.security.web.header.HeaderWriterFilter;

import java.util.Arrays;

/**
 * Spring Security & HTTP Firewall Configuration
 * Configures StrictHttpFirewall and Security Filter Chain with WAF protection.
 */
@Configuration
@EnableWebSecurity
public class SecurityFirewallConfig {

    private final WafFirewallFilter wafFirewallFilter;

    public SecurityFirewallConfig(WafFirewallFilter wafFirewallFilter) {
        this.wafFirewallFilter = wafFirewallFilter;
    }

    /**
     * StrictHttpFirewall bean:
     * Enforces strict URL filtering, blocking path traversal, matrix parameters,
     * illegal characters, and unsafe HTTP verbs.
     */
    @Bean
    public HttpFirewall httpFirewall() {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        // Whitelist safe HTTP methods
        firewall.setAllowedHttpMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD", "PATCH"));
        // Block dangerous URL patterns
        firewall.setAllowUrlEncodedSlash(false);
        firewall.setAllowUrlEncodedPercent(false);
        firewall.setAllowBackSlash(false);
        firewall.setAllowSemicolon(false);
        firewall.setAllowUrlEncodedPeriod(false);
        return firewall;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Stateless REST API: Disable CSRF for /api and H2 console
            .csrf(AbstractHttpConfigurer::disable)
            // Enable CORS
            .cors(Customizer.withDefaults())
            // Configure Security Headers
            .headers(headers -> headers
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                .contentTypeOptions(Customizer.withDefaults())
                .xssProtection(Customizer.withDefaults())
            )
            // Public REST APIs permitted; WAF filter inspects all incoming requests
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .anyRequest().permitAll()
            )
            // Add custom WAF Firewall Filter at the beginning of the chain
            .addFilterBefore(wafFirewallFilter, HeaderWriterFilter.class);

        return http.build();
    }
}
