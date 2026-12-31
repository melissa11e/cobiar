//Responsável por
package com.cobiar.api.controller;

import com.cobiar.api.entity.Catalogo;
import com.cobiar.api.entity.SalaoServico;
import com.cobiar.api.entity.Salao;
import com.cobiar.api.entity.Administrador;
import com.cobiar.api.dto.ServicoCatalogoRequest;
import com.cobiar.api.dto.ServicoPersonalizadoRequest;
import com.cobiar.api.repository.AdministradorRepository;
import com.cobiar.api.repository.CatalogoRepository;
import com.cobiar.api.repository.CabeleireiroRepository;
import com.cobiar.api.repository.SalaoRepository;
import com.cobiar.api.repository.SalaoServicoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:9000")
public class ServicoController {

    private final CatalogoRepository catalogoRepository;
    private final SalaoServicoRepository salaoServicoRepository;
    private final AdministradorRepository administradorRepository;
    private final CabeleireiroRepository cabeleireiroRepository;
    private final SalaoRepository salaoRepository;

    public ServicoController(
            CatalogoRepository catalogoRepository,
            SalaoServicoRepository salaoServicoRepository,
            AdministradorRepository administradorRepository,
            CabeleireiroRepository cabeleireiroRepository,
            SalaoRepository salaoRepository) {

        this.catalogoRepository = catalogoRepository;
        this.salaoServicoRepository = salaoServicoRepository;
        this.administradorRepository = administradorRepository;
        this.cabeleireiroRepository = cabeleireiroRepository;
        this.salaoRepository = salaoRepository;
    }

    // Consulta todos os serviços do catálogo do Cobiar
    @GetMapping("/catalogo")
    public List<Catalogo> listarCatalogo() {
        return catalogoRepository.findAll();
    }

    // Consulta os serviços cadastrados por um salão
    @GetMapping("/saloes/{cdSalao}/servicos")
    public List<SalaoServico> listarServicosSalao(@PathVariable String cdSalao) {

        return salaoServicoRepository.findByCdSalao(cdSalao);
    }

    // Retorna os serviços do salão vinculado ao administrador ou cabeleireiro autenticado.
    @GetMapping({"/me/salao/servicos", "/me/saloes/{cdSalao}/servicos"})
    public List<SalaoServico> listarServicosDoMeuSalao(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable(required = false) String cdSalao) {
        Salao salao = buscarSalaoDoUsuario(jwt, cdSalao);
        return salaoServicoRepository.findByCdSalao(salao.getCdSalao());
    }

    @PostMapping({"/me/salao/servicos/catalogo", "/me/saloes/{cdSalao}/servicos/catalogo"})
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SalaoServico adicionarServicoCatalogo(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable(required = false) String cdSalao,
            @Valid @RequestBody ServicoCatalogoRequest request) {
        Salao salao = buscarSalaoDoAdministrador(jwt, cdSalao);
        Catalogo catalogo = catalogoRepository.findById(request.cdCatalogo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço do catálogo não encontrado."));

        if (salaoServicoRepository.existsByCdSalaoAndCdCatalogo(salao.getCdSalao(), catalogo.getCdCatalogo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este serviço já foi adicionado ao salão.");
        }

        SalaoServico servico = new SalaoServico();
        servico.setCdSalao(salao.getCdSalao());
        servico.setCdCatalogo(catalogo.getCdCatalogo());
        servico.setNmServico(catalogo.getNmServico());
        servico.setDsServico(catalogo.getDsServico());
        servico.setUrlImagem(catalogo.getUrlImagem());
        servico.setVlServico(request.vlServico());
        servico.setDuracaoMinutos(request.duracaoMinutos());
        return salaoServicoRepository.save(servico);
    }

    @PostMapping({"/me/salao/servicos/personalizados", "/me/saloes/{cdSalao}/servicos/personalizados"})
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SalaoServico adicionarServicoPersonalizado(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable(required = false) String cdSalao,
            @Valid @RequestBody ServicoPersonalizadoRequest request) {
        Salao salao = buscarSalaoDoAdministrador(jwt, cdSalao);
        SalaoServico servico = new SalaoServico();
        servico.setCdSalao(salao.getCdSalao());
        servico.setCdCatalogo(null);
        servico.setNmServico(request.nmServico().trim());
        servico.setDsServico(request.dsServico() == null ? null : request.dsServico().trim());
        servico.setVlServico(request.vlServico());
        servico.setDuracaoMinutos(request.duracaoMinutos());
        return salaoServicoRepository.save(servico);
    }

    private Salao buscarSalaoDoUsuario(Jwt jwt, String cdSalao) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária.");
        }

        Optional<Administrador> administrador = administradorRepository.findByIdKeycloak(jwt.getSubject());
        if (administrador.isPresent()) {
            List<Salao> saloes = salaoRepository.findAllByCdAdministrador(
                    administrador.get().getCdAdministrador());
            if (cdSalao != null) {
                return saloes.stream()
                        .filter(salao -> salao.getCdSalao().equals(cdSalao))
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.FORBIDDEN, "O salão selecionado não pertence ao administrador."));
            }
            if (saloes.size() == 1) return saloes.get(0);
            if (saloes.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum salão associado ao administrador.");
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selecione o salão para consultar os serviços.");
        }

        return cabeleireiroRepository.findByIdKeycloak(jwt.getSubject())
                .flatMap(cabeleireiro -> {
                    if (cdSalao != null && !cdSalao.equals(cabeleireiro.getCdSalao())) {
                        return Optional.empty();
                    }
                    return salaoRepository.findByCdSalao(cabeleireiro.getCdSalao());
                })
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "O usuário não possui acesso ao salão selecionado."));
    }

    private Salao buscarSalaoDoAdministrador(Jwt jwt, String cdSalao) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária.");
        }

        Administrador administrador = administradorRepository.findByIdKeycloak(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Apenas administradores podem cadastrar serviços no salão."));
        List<Salao> saloes = salaoRepository.findAllByCdAdministrador(administrador.getCdAdministrador());

        if (cdSalao != null) {
            return saloes.stream()
                    .filter(salao -> salao.getCdSalao().equals(cdSalao))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.FORBIDDEN, "O salão selecionado não pertence ao administrador."));
        }
        if (saloes.size() == 1) return saloes.get(0);
        if (saloes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Administrador sem salão associado.");
        }
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Selecione o salão antes de cadastrar o serviço.");
    }
}
