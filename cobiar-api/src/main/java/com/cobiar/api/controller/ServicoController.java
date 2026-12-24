
package com.cobiar.api.controller;

import com.cobiar.api.entity.Catalogo;
import com.cobiar.api.entity.SalaoServico;
import com.cobiar.api.repository.CatalogoRepository;
import com.cobiar.api.repository.SalaoServicoRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:9000")
public class ServicoController {

    private final CatalogoRepository catalogoRepository;
    private final SalaoServicoRepository salaoServicoRepository;

    public ServicoController(
            CatalogoRepository catalogoRepository,
            SalaoServicoRepository salaoServicoRepository) {

        this.catalogoRepository = catalogoRepository;
        this.salaoServicoRepository = salaoServicoRepository;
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
}
