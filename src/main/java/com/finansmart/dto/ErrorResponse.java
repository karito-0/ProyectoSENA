package com.finansmart.dto;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(Instant instante, int estado, String error, String mensaje, Map<String, String> campos) {}
