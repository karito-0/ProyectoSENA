package com.finansmart.controller;

import com.finansmart.repository.ConsejoRepository;
import com.finansmart.repository.CursoRepository;
import com.finansmart.repository.MetaRepository;
import com.finansmart.repository.MovimientoRepository;
import com.finansmart.repository.UsuarioRepository;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/admin/estadisticas")
public class AdminStatsController {
    private final UsuarioRepository users;private final MovimientoRepository movements;private final MetaRepository goals;private final CursoRepository courses;private final ConsejoRepository tips;
    public AdminStatsController(UsuarioRepository users,MovimientoRepository movements,MetaRepository goals,CursoRepository courses,ConsejoRepository tips){this.users=users;this.movements=movements;this.goals=goals;this.courses=courses;this.tips=tips;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @GetMapping public Map<String,Long> totals(){return Map.of("usuarios",users.count(),"movimientos",movements.count(),"metas",goals.count(),"cursos",courses.count(),"consejos",tips.count());}
}
