package com.cobiar.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cabeleireiro")
public class Cabeleireiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_cabeleireiro")
    private Long cdCabeleireiro;

    @Column(name = "nm_cabeleireiro", nullable = false, length = 150)
    private String nmCabeleireiro;

    @Column(name = "id_keycloak", nullable = false, unique = true, length = 255)
    private String idKeycloak;

    @Column(name = "cd_salao", nullable = false, length = 20)
    private String cdSalao;

    public Cabeleireiro() {
    }

    public Long getCdCabeleireiro() {
        return cdCabeleireiro;
    }

    public void setCdCabeleireiro(Long cdCabeleireiro) {
        this.cdCabeleireiro = cdCabeleireiro;
    }

    public String getNmCabeleireiro() {
        return nmCabeleireiro;
    }

    public void setNmCabeleireiro(String nmCabeleireiro) {
        this.nmCabeleireiro = nmCabeleireiro;
    }

    public String getIdKeycloak() {
        return idKeycloak;
    }

    public void setIdKeycloak(String idKeycloak) {
        this.idKeycloak = idKeycloak;
    }

    public String getCdSalao() {
        return cdSalao;
    }

    public void setCdSalao(String cdSalao) {
        this.cdSalao = cdSalao;
    }
}