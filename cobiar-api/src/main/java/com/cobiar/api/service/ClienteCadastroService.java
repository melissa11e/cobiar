package com.cobiar.api.service;

import com.cobiar.api.dto.ClienteCadastroRequest;
import com.cobiar.api.entity.Cliente;
import com.cobiar.api.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteCadastroService {

    private final ClienteRepository clienteRepository;
    private final KeycloakAdminService keycloakAdminService;

    public ClienteCadastroService(
            ClienteRepository clienteRepository,
            KeycloakAdminService keycloakAdminService) {
        this.clienteRepository = clienteRepository;
        this.keycloakAdminService = keycloakAdminService;
    }

    @Transactional
    public Cliente cadastrar(ClienteCadastroRequest request) {
        String idKeycloak = keycloakAdminService.cadastrarUsuario(
                request.nome(), request.email(), request.senha(), "cliente");

        try {
            Cliente cliente = new Cliente();
            cliente.setNmCliente(request.nome().trim());
            cliente.setIdKeycloak(idKeycloak);
            return clienteRepository.saveAndFlush(cliente);
        } catch (RuntimeException e) {
            try {
                keycloakAdminService.excluirUsuario(idKeycloak);
            } catch (RuntimeException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
    }
}
