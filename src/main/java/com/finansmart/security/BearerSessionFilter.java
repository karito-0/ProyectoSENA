package com.finansmart.security;

import com.finansmart.entity.Rol;
import com.finansmart.entity.Sesion;
import com.finansmart.entity.Usuario;
import com.finansmart.repository.RolRepository;
import com.finansmart.repository.SesionRepository;
import com.finansmart.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class BearerSessionFilter extends OncePerRequestFilter {
    private final SesionRepository sesiones;
    private final UsuarioRepository usuarios;
    private final RolRepository roles;

    public BearerSessionFilter(SesionRepository sesiones, UsuarioRepository usuarios, RolRepository roles) {
        this.sesiones = sesiones;
        this.usuarios = usuarios;
        this.roles = roles;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(7).trim();
            if (!token.isEmpty()) {
                Sesion session = sesiones.findByTokenDigestAndRevocadaEnIsNullAndExpiraEnAfter(
                    TokenDigest.sha256(token), LocalDateTime.now(ZoneOffset.UTC)).orElse(null);
                if (session != null) {
                    Usuario usuario = usuarios.findById(session.getUsuarioId()).orElse(null);
                    if (usuario != null && "ACTIVA".equalsIgnoreCase(usuario.getEstadoCuenta())) {
                        Rol rol = roles.findById(usuario.getRolId()).orElse(null);
                        if (rol != null && rol.getActivo()) {
                            UsuarioPrincipal principal = new UsuarioPrincipal(usuario.getId(),
                                usuario.getCorreoNormalizado(), usuario.getNombreCompleto(), rol.getNombre());
                            var authentication = new UsernamePasswordAuthenticationToken(principal, null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + rol.getNombre().toUpperCase())));
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        }
                    }
                }
            }
        }
        chain.doFilter(request, response);
    }
}
