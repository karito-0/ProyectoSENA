package com.finansmart.controller;

import com.finansmart.dto.ConsejoRequest;
import com.finansmart.entity.Consejo;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.AuditoriaService;
import com.finansmart.service.ConsejoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/consejos")
public class ConsejoController {
    private final ConsejoService service;private final AuditoriaService audit;public ConsejoController(ConsejoService service,AuditoriaService audit){this.service=service;this.audit=audit;}
    @GetMapping("/publicados") public List<Consejo> published(){return service.published();}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @GetMapping public List<Consejo> all(){return service.all();}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @PostMapping public Consejo create(@AuthenticationPrincipal UsuarioPrincipal user,@Valid @RequestBody ConsejoRequest request){Consejo row=service.save(null,request);audit.record(user.id(),"CREAR","CONSEJO",row.getId().toString());return row;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @PutMapping("/{id}") public Consejo update(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id,@Valid @RequestBody ConsejoRequest request){Consejo row=service.save(id,request);audit.record(user.id(),"ACTUALIZAR","CONSEJO",id.toString());return row;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id){service.delete(id);audit.record(user.id(),"ELIMINAR","CONSEJO",id.toString());}
}
