package com.cobiar.api.repository;

import com.cobiar.api.entity.SalaoServico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalaoServicoRepository extends JpaRepository<SalaoServico, Long> {

    List<SalaoServico> findByCdSalao(String cdSalao);

    boolean existsByCdSalaoAndCdCatalogo(String cdSalao, Long cdCatalogo);

}
