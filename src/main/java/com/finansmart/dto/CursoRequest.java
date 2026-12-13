package com.finansmart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CursoRequest(@NotBlank @Size(max = 160) String titulo, @NotBlank String descripcion,
                           @NotBlank @Size(max = 32) String nivel, @PositiveOrZero Integer duracionMinutos,
                           @NotBlank @Size(max = 2048) String uriContenido,
                           @NotBlank @Size(max = 32) String estadoPublicacion) {}
