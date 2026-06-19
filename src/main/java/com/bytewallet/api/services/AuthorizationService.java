package com.bytewallet.api.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

@Service
public class AuthorizationService {

    private final RestTemplate restTemplate;

    public AuthorizationService() {
        this.restTemplate = new RestTemplate();
    }

    record AuthData(Boolean authorization) {
    }

    record AuthResponse(String status, AuthData data) {
    }

    public boolean authorize() {
        try {
            ResponseEntity<AuthResponse> response = restTemplate.getForEntity(
                    "https://util.devi.tools/api/v2/authorize",
                    AuthResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                AuthResponse body = response.getBody();
                if ("success".equals(body.status()) && body.data() != null) {
                    return Boolean.TRUE.equals(body.data().authorization());
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
