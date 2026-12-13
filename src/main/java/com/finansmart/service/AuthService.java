package com.finansmart.service;

import com.finansmart.dto.AuthRequest;
import com.finansmart.dto.AuthResponse;
import com.finansmart.dto.RegistroRequest;
import com.finansmart.dto.UsuarioResponse;
import com.finansmart.entity.Rol;
import com.finansmart.entity.Sesion;
import com.finansmart.entity.Usuario;
import com.finansmart.exception.ConflictException;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.RolRepository;
import com.finansmart.repository.SesionRepository;
import com.finansmart.repository.UsuarioRepository;
import com.finansmart.security.TokenDigest;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.util.EmailNormalizer;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final SesionRepository sesiones;
    private final PasswordEncoder passwordEncoder;
    private final Duration sessionTtl;

    public AuthService(UsuarioRepository usuarios, RolRepository roles, SesionRepository sesiones,
                       PasswordEncoder passwordEncoder,
                       @Value("${finansmart.session.ttl:PT12H}") Duration sessionTtl) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.sesiones = sesiones;
        this.passwordEncoder = passwordEncoder;
        this.sessionTtl = sessionTtl;
    }

    @Transactional
    public AuthResponse register(RegistroRequest request) {
        validatePassword(request.password());
        String correo = normalizeEmail(request.correo());
        if (usuarios.existsByCorreoNormalizadoIgnoreCase(correo)) throw new ConflictException("El correo ya está registrado");
        Rol role = roles.findByNombreIgnoreCaseAndActivoTrue("usuario")
            .orElseThrow(() -> new ResourceNotFoundException("Rol usuario"));
        Usuario user = new Usuario();
        user.setRolId(role.getId());
        user.setNombreCompleto(request.nombreCompleto().trim());
        user.setCorreoNormalizado(correo);
        user.setHashCredencial(passwordEncoder.encode(request.password()));
        user.setEstadoCuenta("ACTIVA");
        user.setFechaRegistro(LocalDateTime.now(ZoneOffset.UTC));
        user.setZonaHoraria(request.zonaHoraria().trim());
        return createSession(usuarios.save(user));
    }

    @Transactional
    public AuthResponse login(AuthRequest request) {
        validatePassword(request.password());
        Usuario user = usuarios.findByCorreoNormalizadoIgnoreCase(normalizeEmail(request.correo()))
            .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getHashCredencial()))
            .filter(candidate -> "ACTIVA".equalsIgnoreCase(candidate.getEstadoCuenta()))
            .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        return createSession(user);
    }

    @Transactional
    public void logout(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return;
        sesiones.findByTokenDigestAndRevocadaEnIsNullAndExpiraEnAfter(TokenDigest.sha256(rawToken), LocalDateTime.now(ZoneOffset.UTC))
            .ifPresent(session -> { session.setRevocadaEn(LocalDateTime.now(ZoneOffset.UTC)); sesiones.save(session); });
    }

    @Transactional(readOnly = true)
    public UsuarioResponse current(UsuarioPrincipal principal) {
        Usuario user = usuarios.findById(principal.id()).orElseThrow(() -> new ResourceNotFoundException("Usuario"));
        Rol role = roles.findById(user.getRolId()).orElseThrow(() -> new ResourceNotFoundException("Rol"));
        return toResponse(user, role);
    }

    private AuthResponse createSession(Usuario user) {
        Rol role = roles.findById(user.getRolId()).orElseThrow(() -> new ResourceNotFoundException("Rol"));
        byte[] tokenBytes = new byte[32];
        RANDOM.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime expires = now.plus(sessionTtl);
        Sesion session = new Sesion();
        session.setUsuarioId(user.getId());
        session.setTokenDigest(TokenDigest.sha256(token));
        session.setEmitidaEn(now);
        session.setExpiraEn(expires);
        sesiones.save(session);
        return new AuthResponse(token, "Bearer", expires, toResponse(user, role));
    }

    private UsuarioResponse toResponse(Usuario user, Rol role) {
        return new UsuarioResponse(user.getId(), user.getNombreCompleto(), user.getCorreoNormalizado(), role.getNombre(), user.getEstadoCuenta());
    }

    private String normalizeEmail(String email) {
        return EmailNormalizer.normalize(email);
    }

    private void validatePassword(String password) {
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (bytes < 8 || bytes > 72) throw new IllegalArgumentException("La contraseña debe ocupar entre 8 y 72 bytes UTF-8");
    }
}
