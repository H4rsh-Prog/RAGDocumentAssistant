package com.h4rsh.ingestion_service.v1.security.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.web.filter.OncePerRequestFilter;

import com.h4rsh.ingestion_service.v1.util.JsonUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class HmacValidationFilter extends OncePerRequestFilter {
    private final JsonUtil jsonUtil;
    private final HmacAuthenticationFilter hmacAuthenticationFilter;

    public HmacValidationFilter(JsonUtil jsonUtil, HmacAuthenticationFilter hmacAuthenticationFilter) {
        this.jsonUtil = jsonUtil;
        this.hmacAuthenticationFilter = hmacAuthenticationFilter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            request.getHeader("Hmac-Signature");

            String authToken = request.getHeader("Authorization").substring(6);
            String credentials = new String(Base64.getDecoder().decode(authToken));
            credentials.substring(0, credentials.indexOf(":"));

            String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            payload = jsonUtil.toCanonicalJson(payload);

        } catch (Exception e) {
            throw e;
        }

        hmacAuthenticationFilter.doFilter(request, response, filterChain);
    }
}
