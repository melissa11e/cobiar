package com.cobiar.api.controller;

import com.cobiar.api.dto.SalaoRequest;
import com.cobiar.api.entity.Administrador;
import com.cobiar.api.entity.Salao;
import com.cobiar.api.repository.AdministradorRepository;
import com.cobiar.api.repository.SalaoRepository;
import com.cobiar.api.service.CodigoSalaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/me/saloes")
@CrossOrigin(origins = "http://localhost:9000")
public class SalaoController {

    private final AdministradorRepository administradorRepository;
    private final SalaoRepository salaoRepository;
    private final CodigoSalaoService codigoSalaoService;

    public SalaoController(
            AdministradorRepository administradorRepository,
            SalaoRepository salaoRepository,
            CodigoSalaoService codigoSalaoService) {
        this.administradorRepository = administradorRepository;
        this.salaoRepository = salaoRepository;
        this.codigoSalaoService = codigoSalaoService;
    }

    @GetMapping
    public List<Salao> listarMeusSaloes(@AuthenticationPrincipal Jwt jwt) {
        Administrador administrador = buscarAdministrador(jwt);
        return salaoRepository.findAllByCdAdministrador(administrador.getCdAdministrador());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Salao cadastrarSalao(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SalaoRequest request) {
        Administrador administrador = buscarAdministrador(jwt);

        Salao salao = new Salao();
        salao.setCdSalao(codigoSalaoService.gerarCodigo());
        salao.setCdAdministrador(administrador.getCdAdministrador());
        salao.setNmSalao(request.nmSalao().trim());
        salao.setCep(request.cep().trim());
        salao.setLogradouro(request.logradouro().trim());
        salao.setNumero(request.numero().trim());
        salao.setComplemento(vazioParaNull(request.complemento()));
        salao.setBairro(request.bairro().trim());
        salao.setCidade(request.cidade().trim());
        salao.setEstado(request.estado().trim().toUpperCase(Locale.ROOT));

        return salaoRepository.save(salao);
    }

    private Administrador buscarAdministrador(Jwt jwt) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "AutenticaÃ§Ã£o necessÃ¡ria.");
        }

        return administradorRepository.findByIdKeycloak(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "O usuÃ¡rio autenticado nÃ£o possui perfil de administrador."));
    }

    private String vazioParaNull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
