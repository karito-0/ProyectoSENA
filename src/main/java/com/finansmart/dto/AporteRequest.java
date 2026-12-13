package com.finansmart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AporteRequest(
    @NotNull @DecimalMin("0.01") @Digits(integer = 13, fraction = 2) BigDecimal montoCop,
    @NotNull LocalDate fecha,
    @Size(max = 500) String nota
) {}
