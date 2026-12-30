package com.h4rsh.ingestion_service.v1.service.impl;

import com.h4rsh.ingestion_service.v1.util.JsonUtil;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.dto.HmacRequest;
import com.h4rsh.ingestion_service.v1.service.HmacService;

@Service
public class HmacServiceImpl implements HmacService {
    private final JsonUtil jsonUtil;
    private final String HMAC_SHA256_ALGO = "HmacSHA256";
    private final String secretKey; 

    public HmacServiceImpl(@Value("${hmac.secret}") String secretKey, JsonUtil jsonUtil) {
        this.secretKey = secretKey;
        this.jsonUtil = jsonUtil;
    }

    @Override
    public void validate(String incomingSignature, HmacRequest request) {
        String canonicalBody = jsonUtil.toCanonicalJson(request.body());
        String payload = String.format("%s:%s:%s:%s", request.endpoint(), request.method(), request.tenant(), canonicalBody);
        String signature = generateSignature(payload);
        if (!Objects.equals(incomingSignature, signature)) {
            throw new IllegalArgumentException("Invalid HMAC signature");
        }
    }

    public String generateSignature(String payload) {
        
        if(Objects.requireNonNull(payload).isBlank()) {throw new IllegalArgumentException("Please provide a valid payload");}
        
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256_ALGO);
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), HMAC_SHA256_ALGO));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException("Failed to generate HMAC signature", exception);
        }
    }
    
}
