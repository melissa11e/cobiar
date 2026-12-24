package com.cobiar.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "administrador")
public class Administrador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_administrador")
    private Long cdAdministrador;

    @Column(name = "nm_administrador", nullable = false, length = 150)
    private String nmAdministrador;

    @Column(name = "id_keycloak", nullable = false, unique = true, length = 255)
    private String idKeycloak;

    public Long getCdAdministrador() {
        return cdAdministrador;
    }

    public void setCdAdministrador(Long cdAdministrador) {
        this.cdAdministrador = cdAdministrador;
    }

    public String getNmAdministrador() {
        return nmAdministrador;
    }

    public void setNmAdministrador(String nmAdministrador) {
        this.nmAdministrador = nmAdministrador;
    }

    public String getIdKeycloak() {
        return idKeycloak;
    }

    public void setIdKeycloak(String idKeycloak) {
        this.idKeycloak = idKeycloak;
    }
}