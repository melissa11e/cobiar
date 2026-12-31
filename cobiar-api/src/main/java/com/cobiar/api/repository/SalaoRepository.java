package com.cobiar.api.repository;

import com.cobiar.api.entity.Salao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalaoRepository extends JpaRepository<Salao, String> {

    Optional<Salao> findByCdSalao(String cdSalao);

    Optional<Salao> findByCdAdministrador(Long cdAdministrador);

    List<Salao> findAllByCdAdministrador(Long cdAdministrador);

    boolean existsByCdSalao(String cdSalao);
}
