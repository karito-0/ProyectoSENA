package com.finansmart.controller;

import com.finansmart.dto.MovimientoRequest;
import com.finansmart.entity.Movimiento;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.MovimientoService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {
    private final MovimientoService service;public MovimientoController(MovimientoService service){this.service=service;}
    @GetMapping public List<Movimiento> list(@AuthenticationPrincipal UsuarioPrincipal user,@RequestParam(required=false) LocalDate desde,@RequestParam(required=false) LocalDate hasta,@RequestParam(required=false) String tipo,@RequestParam(required=false) Long categoriaId){return service.list(user.id(),desde,hasta,tipo,categoriaId);}
    @PostMapping public Movimiento create(@AuthenticationPrincipal UsuarioPrincipal user,@Valid @RequestBody MovimientoRequest request){return service.create(user.id(),request);}
    @PutMapping("/{id}") public Movimiento update(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id,@Valid @RequestBody MovimientoRequest request){return service.update(user.id(),id,request);}
    @DeleteMapping("/{id}") public void delete(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id){service.delete(user.id(),id);}
}
