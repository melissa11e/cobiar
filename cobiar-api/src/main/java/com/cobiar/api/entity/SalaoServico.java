package com.cobiar.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "salao_servicos")
public class SalaoServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_servico")
    private Long cdServico;

    @Column(name = "cd_salao", nullable = false, length = 20)
    private String cdSalao;

    @Column(name = "cd_catalogo")
    private Long cdCatalogo;

    @Column(name = "nm_servico", nullable = false, length = 150)
    private String nmServico;

    @Column(name = "ds_servico", columnDefinition = "text")
    private String dsServico;

    @Column(name = "url_imagem", length = 500)
    private String urlImagem;

    @Column(name = "vl_servico", nullable = false, precision = 10, scale = 2)
    private BigDecimal vlServico;

    @Column(name = "duracao_minutos", nullable = false)
    private Integer duracaoMinutos;

    public SalaoServico() {
    }

    public Long getCdServico() {
        return cdServico;
    }

    public String getCdSalao() {
        return cdSalao;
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

    public BigDecimal getVlServico() {
        return vlServico;
    }

    public Integer getDuracaoMinutos() {
        return duracaoMinutos;
    }
}