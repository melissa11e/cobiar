//Responsável por
package com.cobiar.api.controller;

import com.cobiar.api.entity.Catalogo;
import com.cobiar.api.entity.SalaoServico;
import com.cobiar.api.entity.Salao;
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
    @GetMapping("/me/salao/servicos")
    public List<SalaoServico> listarServicosDoMeuSalao(@AuthenticationPrincipal Jwt jwt) {
        String idKeycloak = jwt.getSubject();

        Salao salao = administradorRepository.findByIdKeycloak(idKeycloak)
                .flatMap(administrador -> salaoRepository.findByCdAdministrador(administrador.getCdAdministrador()))
                .or(() -> cabeleireiroRepository.findByIdKeycloak(idKeycloak)
                        .flatMap(cabeleireiro -> salaoRepository.findByCdSalao(cabeleireiro.getCdSalao())))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Salão vinculado ao usuário não encontrado."));

        return salaoServicoRepository.findByCdSalao(salao.getCdSalao());
    }

    @PostMapping("/me/salao/servicos/catalogo")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SalaoServico adicionarServicoCatalogo(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ServicoCatalogoRequest request) {
        Salao salao = buscarSalaoDoAdministrador(jwt);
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

    @PostMapping("/me/salao/servicos/personalizados")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SalaoServico adicionarServicoPersonalizado(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ServicoPersonalizadoRequest request) {
        Salao salao = buscarSalaoDoAdministrador(jwt);
        SalaoServico servico = new SalaoServico();
        servico.setCdSalao(salao.getCdSalao());
        servico.setCdCatalogo(null);
        servico.setNmServico(request.nmServico().trim());
        servico.setDsServico(request.dsServico() == null ? null : request.dsServico().trim());
        servico.setVlServico(request.vlServico());
        servico.setDuracaoMinutos(request.duracaoMinutos());
        return salaoServicoRepository.save(servico);
    }

    private Salao buscarSalaoDoAdministrador(Jwt jwt) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária.");
        }
        return administradorRepository.findByIdKeycloak(jwt.getSubject())
                .flatMap(administrador -> salaoRepository.findByCdAdministrador(administrador.getCdAdministrador()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrador sem salão associado."));
    }
}
