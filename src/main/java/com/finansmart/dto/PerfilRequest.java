package com.finansmart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilRequest(@NotBlank @Size(min = 2, max = 120) String nombreCompleto,
                            @NotBlank @Size(max = 64) String zonaHoraria) {}
