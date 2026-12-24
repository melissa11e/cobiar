package com.cobiar.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "salao")
public class Salao {

    @Id
    @Column(name = "cd_salao", nullable = false, length = 20)
    private String cdSalao;

    @Column(name = "nm_salao", nullable = false, length = 150)
    private String nmSalao;

    @Column(name = "cd_administrador", nullable = false)
    private Long cdAdministrador;

    @Column(name = "cep", nullable = false, length = 9)
    private String cep;

    @Column(name = "logradouro", nullable = false, length = 150)
    private String logradouro;

    @Column(name = "numero", nullable = false, length = 20)
    private String numero;

    @Column(name = "complemento", length = 100)
    private String complemento;

    @Column(name = "bairro", nullable = false, length = 100)
    private String bairro;

    @Column(name = "cidade", nullable = false, length = 100)
    private String cidade;

    @Column(name = "estado", nullable = false, length = 2)
    private String estado;

    public Salao() {
    }

    public String getCdSalao() {
        return cdSalao;
    }

    public void setCdSalao(String cdSalao) {
        this.cdSalao = cdSalao;
    }

    public String getNmSalao() {
        return nmSalao;
    }

    public void setNmSalao(String nmSalao) {
        this.nmSalao = nmSalao;
    }

    public Long getCdAdministrador() {
        return cdAdministrador;
    }

    public void setCdAdministrador(Long cdAdministrador) {
        this.cdAdministrador = cdAdministrador;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}