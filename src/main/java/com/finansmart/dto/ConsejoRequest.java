package com.finansmart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ConsejoRequest(@NotBlank @Size(max = 160) String titulo, @NotBlank String contenido,
                             @NotBlank @Size(max = 64) String tema, @NotNull LocalDate vigenciaDesde,
                             LocalDate vigenciaHasta, @NotBlank @Size(max = 32) String estadoPublicacion) {}
