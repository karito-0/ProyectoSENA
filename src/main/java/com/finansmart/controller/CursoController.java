package com.finansmart.controller;

import com.finansmart.dto.CursoRequest;
import com.finansmart.entity.Curso;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.AuditoriaService;
import com.finansmart.service.CursoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/cursos")
public class CursoController {
    private final CursoService service;private final AuditoriaService audit;public CursoController(CursoService service,AuditoriaService audit){this.service=service;this.audit=audit;}
    @GetMapping("/publicados") public List<Curso> published(){return service.published();}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @GetMapping public List<Curso> all(){return service.all();}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @PostMapping public Curso create(@AuthenticationPrincipal UsuarioPrincipal user,@Valid @RequestBody CursoRequest request){Curso row=service.save(null,request);audit.record(user.id(),"CREAR","CURSO",row.getId().toString());return row;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @PutMapping("/{id}") public Curso update(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id,@Valid @RequestBody CursoRequest request){Curso row=service.save(id,request);audit.record(user.id(),"ACTUALIZAR","CURSO",id.toString());return row;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id){service.delete(id);audit.record(user.id(),"ELIMINAR","CURSO",id.toString());}
}
