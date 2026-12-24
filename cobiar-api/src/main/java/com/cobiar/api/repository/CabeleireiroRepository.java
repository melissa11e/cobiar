package com.cobiar.api.repository;

import com.cobiar.api.entity.Cabeleireiro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CabeleireiroRepository extends JpaRepository<Cabeleireiro, Long> {

    Optional<Cabeleireiro> findByIdKeycloak(String idKeycloak);

    boolean existsByCdSalao(String cdSalao);
}