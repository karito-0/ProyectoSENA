package com.finansmart.controller;

import com.finansmart.dto.PresupuestoRequest;
import com.finansmart.entity.Presupuesto;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.PresupuestoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/presupuestos")
public class PresupuestoController {
    private final PresupuestoService service;public PresupuestoController(PresupuestoService service){this.service=service;}
    @GetMapping public List<Map<String,Object>> list(@AuthenticationPrincipal UsuarioPrincipal user){return service.list(user.id());}
    @PostMapping public Presupuesto create(@AuthenticationPrincipal UsuarioPrincipal user,@Valid @RequestBody PresupuestoRequest request){return service.create(user.id(),request);}
    @PutMapping("/{id}") public Presupuesto update(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id,@Valid @RequestBody PresupuestoRequest request){return service.update(user.id(),id,request);}
    @DeleteMapping("/{id}") public void delete(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id){service.delete(user.id(),id);}
}
