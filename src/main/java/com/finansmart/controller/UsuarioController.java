package com.finansmart.controller;

import com.finansmart.dto.PerfilRequest;
import com.finansmart.dto.UsuarioResponse;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.UsuarioService;
import com.finansmart.service.AuditoriaService;
import com.finansmart.repository.RolRepository;
import com.finansmart.entity.Rol;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UsuarioController {
    private final UsuarioService service;private final AuditoriaService audit;private final RolRepository roles;public UsuarioController(UsuarioService service,AuditoriaService audit,RolRepository roles){this.service=service;this.audit=audit;this.roles=roles;}
    @GetMapping("/users/me") public UsuarioResponse me(@AuthenticationPrincipal UsuarioPrincipal user){return service.get(user.id());}
    @PatchMapping("/users/me") public UsuarioResponse updateMe(@AuthenticationPrincipal UsuarioPrincipal user,@Valid @RequestBody PerfilRequest request){return service.updateProfile(user.id(),request);}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @GetMapping("/admin/users") public List<UsuarioResponse> list(){return service.list();}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @GetMapping("/admin/roles") public List<Rol> roles(){return roles.findAll();}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @GetMapping("/admin/users/{id}") public UsuarioResponse get(@PathVariable Long id){return service.get(id);}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @PatchMapping("/admin/users/{id}/role") public UsuarioResponse role(@AuthenticationPrincipal UsuarioPrincipal actor,@PathVariable Long id,@RequestParam Long roleId){UsuarioResponse result=service.setRole(id,roleId);audit.record(actor.id(),"CAMBIAR_ROL","USUARIO",id.toString());return result;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @PatchMapping("/admin/users/{id}/active") public UsuarioResponse active(@AuthenticationPrincipal UsuarioPrincipal actor,@PathVariable Long id,@RequestParam boolean value){UsuarioResponse result=service.setActive(id,value);audit.record(actor.id(),value?"ACTIVAR":"DESACTIVAR","USUARIO",id.toString());return result;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @DeleteMapping("/admin/users/{id}") public UsuarioResponse deactivate(@AuthenticationPrincipal UsuarioPrincipal actor,@PathVariable Long id){UsuarioResponse result=service.setActive(id,false);audit.record(actor.id(),"DESACTIVAR","USUARIO",id.toString());return result;}
}
