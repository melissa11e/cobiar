
package com.cobiar.api.controller;

import com.cobiar.api.service.KeycloakAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@RestController
@RequestMapping("/api/teste-keycloak")
public class TesteKeycloakController {

    private final KeycloakAdminService keycloakAdminService;

    public TesteKeycloakController(
            KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> testarConexao() {

        try {
            keycloakAdminService.testarConexao();

            return ResponseEntity.ok(
                Map.of("mensagem", "Conexão com Keycloak realizada com sucesso!")
            );

        } catch (RestClientException | IllegalStateException e) {

            return ResponseEntity.status(502).body(
                Map.of("erro", "Não foi possível autenticar no Keycloak.")
            );
        }
    }


}
