package com.cobiar.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ServicoPersonalizadoRequest(
        @NotBlank @Size(max = 150) String nmServico,
        @Size(max = 10000) String dsServico,
        @NotNull @DecimalMin("0.00") BigDecimal vlServico,
        @NotNull @Positive Integer duracaoMinutos) {
}
