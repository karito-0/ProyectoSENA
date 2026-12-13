package com.finansmart.controller;

import com.finansmart.dto.AuthRequest;
import com.finansmart.dto.AuthResponse;
import com.finansmart.dto.RegistroRequest;
import com.finansmart.dto.UsuarioResponse;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }
    @PostMapping("/register") public AuthResponse register(@Valid @RequestBody RegistroRequest request) { return auth.register(request); }
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody AuthRequest request) { return auth.login(request); }
    @PostMapping("/logout") public void logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String header) { auth.logout(header != null && header.startsWith("Bearer ") ? header.substring(7) : null); }
    @GetMapping("/me") public UsuarioResponse me(@AuthenticationPrincipal UsuarioPrincipal principal) { return auth.current(principal); }
}
