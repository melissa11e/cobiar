package com.cobiar.api.controller;

import com.cobiar.api.dto.ClienteCadastroRequest;
import com.cobiar.api.entity.Cliente;
import com.cobiar.api.service.ClienteCadastroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/cadastro")
@CrossOrigin(origins = "http://localhost:9000")
public class CadastroController {

    private final ClienteCadastroService clienteCadastroService;

    public CadastroController(ClienteCadastroService clienteCadastroService) {
        this.clienteCadastroService = clienteCadastroService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> cadastrarCliente(
            @Valid @RequestBody ClienteCadastroRequest request) {
        Cliente cliente = clienteCadastroService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensagem", "Cliente cadastrado com sucesso.",
                "id", cliente.getIdKeycloak()
        ));
    }
}
