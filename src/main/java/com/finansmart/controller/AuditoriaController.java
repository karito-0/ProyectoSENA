package com.finansmart.controller;

import com.finansmart.entity.Auditoria;
import com.finansmart.service.AuditoriaService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/admin/auditoria")
public class AuditoriaController {
    private final AuditoriaService service;public AuditoriaController(AuditoriaService service){this.service=service;}
    @PreAuthorize("hasRole('ADMINISTRADOR')") @GetMapping public List<Auditoria> list(){return service.list();}
}
