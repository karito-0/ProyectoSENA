package com.finansmart.service;

import com.finansmart.dto.UsuarioResponse;
import com.finansmart.dto.PerfilRequest;
import com.finansmart.entity.Rol;
import com.finansmart.entity.Usuario;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.RolRepository;
import com.finansmart.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final RolRepository roles;

    public UsuarioService(UsuarioRepository usuarios, RolRepository roles) { this.usuarios = usuarios; this.roles = roles; }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> list() { return usuarios.findAll().stream().map(this::response).toList(); }

    @Transactional(readOnly = true)
    public UsuarioResponse get(Long id) { return response(usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario"))); }

    @Transactional
    public UsuarioResponse setActive(Long id, boolean active) {
        Usuario user = usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario"));
        user.setEstadoCuenta(active ? "ACTIVA" : "INACTIVA");
        return response(usuarios.save(user));
    }

    @Transactional
    public UsuarioResponse updateProfile(Long id, PerfilRequest request) {
        Usuario user = usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario"));
        user.setNombreCompleto(request.nombreCompleto().trim());
        user.setZonaHoraria(request.zonaHoraria().trim());
        return response(usuarios.save(user));
    }

    @Transactional
    public UsuarioResponse setRole(Long id, Long roleId) {
        Usuario user = usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario"));
        Rol role = roles.findById(roleId).filter(Rol::getActivo).orElseThrow(() -> new ResourceNotFoundException("Rol activo"));
        user.setRolId(role.getId());
        return response(usuarios.save(user));
    }

    @Transactional
    public void delete(Long id) {
        if (!usuarios.existsById(id)) throw new ResourceNotFoundException("Usuario");
        usuarios.deleteById(id);
    }

    private UsuarioResponse response(Usuario user) {
        Rol role = roles.findById(user.getRolId()).orElseThrow(() -> new ResourceNotFoundException("Rol"));
        return new UsuarioResponse(user.getId(), user.getNombreCompleto(), user.getCorreoNormalizado(), role.getNombre(), user.getEstadoCuenta());
    }
}
