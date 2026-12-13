package com.finansmart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PresupuestoRequest(
    @NotNull Long categoriaId,
    @NotNull @DecimalMin("0.01") @Digits(integer = 13, fraction = 2) BigDecimal montoLimiteCop,
    @NotNull LocalDate periodoInicio,
    @NotNull LocalDate periodoFinExclusivo,
    @NotBlank String periodoGranularidad
) {}
