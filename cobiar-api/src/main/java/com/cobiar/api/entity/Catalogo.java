package com.cobiar.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "catalogo")
public class Catalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_catalogo")
    private Long cdCatalogo;

    @Column(name = "nm_servico", nullable = false, length = 150)
    private String nmServico;

    @Column(name = "ds_servico", columnDefinition = "text")
    private String dsServico;

    @Column(name = "url_imagem", length = 500)
    private String urlImagem;

    public Catalogo() {
    }

    public Long getCdCatalogo() {
        return cdCatalogo;
    }

    public String getNmServico() {
        return nmServico;
    }

    public String getDsServico() {
        return dsServico;
    }

    public String getUrlImagem() {
        return urlImagem;
    }
}