//Responsável por
package com.cobiar.api.controller;

import com.cobiar.api.entity.Catalogo;
import com.cobiar.api.entity.SalaoServico;
import com.cobiar.api.entity.Salao;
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
}
