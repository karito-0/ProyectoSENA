package com.finansmart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(@NotBlank @Size(max = 80) String nombre, @NotBlank String tipoMovimiento,
                               String descripcion, @NotBlank @Size(max = 32) String color, boolean activa) {}
