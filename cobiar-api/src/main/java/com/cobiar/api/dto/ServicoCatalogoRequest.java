package com.cobiar.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ServicoCatalogoRequest(
        @NotNull @Positive Long cdCatalogo,
        @NotNull @DecimalMin("0.00") BigDecimal vlServico,
        @NotNull @Positive Integer duracaoMinutos) {
}
