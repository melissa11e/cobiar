
package com.cobiar.api.repository;

import com.cobiar.api.entity.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdministradorRepository
        extends JpaRepository<Administrador, Long> {

    Optional<Administrador> findByIdKeycloak(String idKeycloak);
}
