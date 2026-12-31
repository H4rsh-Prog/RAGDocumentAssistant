package com.h4rsh.ingestion_service.v1.security.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.h4rsh.ingestion_service.v1.dto.HmacRequest;
import com.h4rsh.ingestion_service.v1.security.token.HmacAuthenticationToken;
import com.h4rsh.ingestion_service.v1.service.HmacService;
import com.h4rsh.ingestion_service.v1.util.JsonUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class HmacAuthenticationFilter extends OncePerRequestFilter{
    private final HmacService hmacService;
    private final JsonUtil jsonUtil;    

    public HmacAuthenticationFilter(HmacService hmacService, JsonUtil jsonUtil) {
        this.hmacService = hmacService;
        this.jsonUtil = jsonUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String incomingSignature = request.getHeader("Hmac-Signature");

        String endpoint = request.getContextPath();
        String method = request.getMethod();
        String authToken = request.getHeader("Authorization").substring(6);
        String credentials = new String(Base64.getDecoder().decode(authToken));
        String tenantId = credentials.substring(0, credentials.indexOf(":"));

        
        String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        payload = jsonUtil.toCanonicalJson(payload);

        hmacService.validate(incomingSignature, new HmacRequest(endpoint, method, tenantId, payload));

        setAuthenticatedContext(tenantId, credentials);
        filterChain.doFilter(request, response);
    }
    
    public void setAuthenticatedContext(String principal, String credentials) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        Authentication auth = new HmacAuthenticationToken(principal, credentials, Collections.emptyList());
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }
}
