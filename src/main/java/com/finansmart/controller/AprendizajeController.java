package com.finansmart.controller;

import com.finansmart.entity.Recomendacion;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.RecomendacionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/recomendaciones")
public class AprendizajeController {
    private final RecomendacionService service;public AprendizajeController(RecomendacionService service){this.service=service;}
    @GetMapping public java.util.List<Recomendacion> list(@AuthenticationPrincipal UsuarioPrincipal user){return service.listFor(user.id());}
}
