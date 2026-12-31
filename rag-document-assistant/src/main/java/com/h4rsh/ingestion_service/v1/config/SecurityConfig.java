package com.h4rsh.ingestion_service.v1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutFilter;

import com.h4rsh.ingestion_service.v1.security.filter.HmacAuthenticationFilter;
import com.h4rsh.ingestion_service.v1.security.filter.HmacValidationFilter;
import com.h4rsh.ingestion_service.v1.security.filter.HttpServletRequestCacheFilter;
import com.h4rsh.ingestion_service.v1.service.HmacService;
import com.h4rsh.ingestion_service.v1.util.JsonUtil;

@Configuration
public class SecurityConfig {
    private final HmacService hmacService;
    private final JsonUtil jsonUtil;

    public SecurityConfig(HmacService hmacService, JsonUtil jsonUtil) {
        this.hmacService = hmacService;
        this.jsonUtil = jsonUtil;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())

                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .addFilterAfter(new HttpServletRequestCacheFilter(), LogoutFilter.class)
                .addFilterAfter(new HmacValidationFilter(jsonUtil, new HmacAuthenticationFilter(hmacService, jsonUtil)),
                        HttpServletRequestCacheFilter.class)

                .build();
    }
}
