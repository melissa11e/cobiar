package com.cobiar.api.controller;

import com.cobiar.api.dto.CadastroRequest;
import com.cobiar.api.service.CadastroService;
import jakarta.validation.Valid;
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

    private final CadastroService cadastroService;

    public CadastroController(CadastroService cadastroService) {
        this.cadastroService = cadastroService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> cadastrar(
            @Valid @RequestBody CadastroRequest request) {
        return ResponseEntity.status(201).body(Map.of(
                "mensagem", cadastroService.cadastrar(request)));
    }
}
