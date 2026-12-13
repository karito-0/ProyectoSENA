package com.finansmart.controller;

import com.finansmart.dto.CategoriaRequest;
import com.finansmart.entity.Categoria;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.AuditoriaService;
import com.finansmart.service.CategoriaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CategoriaService service;private final AuditoriaService audit;
    public CategoriaController(CategoriaService service,AuditoriaService audit){this.service=service;this.audit=audit;}
    @GetMapping public List<Categoria> list(@RequestParam(required=false) String tipo){return service.active(tipo);}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @GetMapping("/admin") public List<Categoria> all(){return service.all();}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @PostMapping public Categoria create(@AuthenticationPrincipal UsuarioPrincipal user,@Valid @RequestBody CategoriaRequest request){Categoria row=service.save(null,request);audit.record(user.id(),"CREAR","CATEGORIA",row.getId().toString());return row;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @PutMapping("/{id}") public Categoria update(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id,@Valid @RequestBody CategoriaRequest request){Categoria row=service.save(id,request);audit.record(user.id(),"ACTUALIZAR","CATEGORIA",id.toString());return row;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id){service.delete(id);audit.record(user.id(),"ELIMINAR","CATEGORIA",id.toString());}
}
