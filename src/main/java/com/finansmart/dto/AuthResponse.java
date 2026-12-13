package com.finansmart.dto;

import java.time.LocalDateTime;

public record AuthResponse(String token, String tipo, LocalDateTime expiraEn, UsuarioResponse usuario) {}
