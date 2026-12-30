
package com.cobiar.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Service
public class KeycloakAdminService {

    private final RestClient restClient;

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    public KeycloakAdminService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public String obterTokenAdministrativo() {

        String url = serverUrl
                + "/realms/" + realm
                + "/protocol/openid-connect/token";

        MultiValueMap<String, String> dados =
                new LinkedMultiValueMap<>();

        dados.add("grant_type", "client_credentials");
        dados.add("client_id", clientId);
        dados.add("client_secret", clientSecret);

        Map<?, ?> resposta = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(dados)
                .retrieve()
                .body(Map.class);

        if (resposta == null || !(resposta.get("access_token") instanceof String token)
                || token.isBlank()) {
            throw new IllegalStateException(
                    "O Keycloak não retornou um token administrativo."
            );
        }

        return token;
    }

public void testarConexao() {

    String token = obterTokenAdministrativo();

    restClient.get()
            .uri(serverUrl + "/admin/realms/" + realm)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .retrieve()
            .toBodilessEntity();

    System.out.println("Acesso à API administrativa confirmado!");
}

    public String criarUsuario(String nome, String email, String senha) {

        String[] partesNome = nome.trim().split("\\s+", 2);

        String primeiroNome = partesNome[0];
        String sobrenome = partesNome.length > 1 ? partesNome[1] : "";

        Map<String, Object> usuario = Map.of(
                "username", email,
                "email", email,
                "firstName", primeiroNome,
                "lastName", sobrenome,
                "enabled", true,
                "emailVerified", false,
                "credentials", List.of(
                        Map.of(
                                "type", "password",
                                "value", senha,
                                "temporary", false
                        )
                )
        );

        ResponseEntity<Void> resposta;
        try {
            resposta = restClient.post()
                    .uri(serverUrl + "/admin/realms/" + realm + "/users")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + obterTokenAdministrativo())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(usuario)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 409) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Este e-mail já está cadastrado. Entre na sua conta ou use outro e-mail.");
            }
            if (e.getStatusCode().value() == 400) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "O Keycloak recusou os dados informados. Confira se a senha atende aos requisitos e tente novamente.");
            }
            throw e;
        }

        URI localizacao = resposta.getHeaders().getLocation();

        if (localizacao == null) {
            throw new IllegalStateException(
                    "O Keycloak criou o usuário, mas não retornou seu identificador."
            );
        }

        String caminho = localizacao.getPath();

        return caminho.substring(caminho.lastIndexOf('/') + 1);
    }

    public void atribuirRole(String idUsuario, String nomeRole) {

        String token = obterTokenAdministrativo();

        // Busca a role cadastrada no Realm.
        Map<?, ?> role = restClient.get()
                .uri(serverUrl + "/admin/realms/" + realm + "/roles/" + nomeRole)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(Map.class);

        if (role == null || role.get("id") == null) {
            throw new IllegalStateException(
                    "A role " + nomeRole + " não foi encontrada no Keycloak."
            );
        }

        // Atribui a role ao usuário.
        restClient.post()
                .uri(serverUrl + "/admin/realms/" + realm
                        + "/users/" + idUsuario + "/role-mappings/realm")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }

    public void excluirUsuario(String idUsuario) {
        restClient.delete()
                .uri(serverUrl + "/admin/realms/" + realm + "/users/" + idUsuario)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + obterTokenAdministrativo())
                .retrieve()
                .toBodilessEntity();
    }

public String cadastrarUsuario(String nome, String email, String senha, String perfil) {
        String idUsuario = criarUsuario(nome, email, senha);
        try {
            atribuirRole(idUsuario, perfil);
        } catch (RuntimeException e) {
            try {
                excluirUsuario(idUsuario);
            } catch (RuntimeException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
        return idUsuario;
    }
}
