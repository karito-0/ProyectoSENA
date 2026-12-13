package com.finansmart.controller;

import com.finansmart.dto.ReporteRequest;
import com.finansmart.entity.Reporte;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.ReporteService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {
    private final ReporteService service;public ReporteController(ReporteService service){this.service=service;}
    @GetMapping("/resumen") public Map<String,Object> summary(@AuthenticationPrincipal UsuarioPrincipal user,@RequestParam LocalDate desde,@RequestParam LocalDate hasta){return service.summary(user.id(),desde,hasta);}
    @GetMapping public List<Reporte> list(@AuthenticationPrincipal UsuarioPrincipal user){return service.list(user.id());}
    @PostMapping public Reporte create(@AuthenticationPrincipal UsuarioPrincipal user,@Valid @RequestBody ReporteRequest request){return service.createSnapshot(user.id(),request.desde(),request.hasta(),request.granularidad());}
    @GetMapping(value="/exportar",produces="text/csv") public ResponseEntity<byte[]> export(@AuthenticationPrincipal UsuarioPrincipal user,@RequestParam LocalDate desde,@RequestParam LocalDate hasta){Map<String,Object> s=service.summary(user.id(),desde,hasta);String csv="concepto,valor_cop\r\ningresos,"+s.get("ingresosCop")+"\r\ngastos,"+s.get("gastosCop")+"\r\nbalance,"+s.get("balanceCop")+"\r\ntasa_ahorro,"+s.get("tasaAhorro")+"\r\n";return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=finansmart-reporte.csv").contentType(new MediaType("text","csv",StandardCharsets.UTF_8)).body(csv.getBytes(StandardCharsets.UTF_8));}
}
