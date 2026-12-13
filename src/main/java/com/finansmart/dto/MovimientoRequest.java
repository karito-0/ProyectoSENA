package com.finansmart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimientoRequest(
    @NotNull Long categoriaId,
    @NotBlank String tipo,
    @NotNull LocalDate fecha,
    @NotNull @DecimalMin("0.01") @Digits(integer = 13, fraction = 2) BigDecimal montoCop,
    @NotBlank @Size(max = 500) String descripcion
) {}
