package com.finansmart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ReporteRequest(@NotNull LocalDate desde, @NotNull LocalDate hasta, @NotBlank String granularidad) {}
