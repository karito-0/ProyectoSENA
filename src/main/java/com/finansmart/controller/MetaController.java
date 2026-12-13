package com.finansmart.controller;

import com.finansmart.dto.AporteRequest;
import com.finansmart.dto.MetaRequest;
import com.finansmart.entity.AporteMeta;
import com.finansmart.entity.Meta;
import com.finansmart.security.UsuarioPrincipal;
import com.finansmart.service.MetaService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/metas")
public class MetaController {
    private final MetaService service;public MetaController(MetaService service){this.service=service;}
    @GetMapping public List<Map<String,Object>> list(@AuthenticationPrincipal UsuarioPrincipal user){return service.list(user.id());}
    @PostMapping public Meta create(@AuthenticationPrincipal UsuarioPrincipal user,@Valid @RequestBody MetaRequest request){return service.create(user.id(),request);}
    @PutMapping("/{id}") public Meta update(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id,@Valid @RequestBody MetaRequest request){return service.update(user.id(),id,request);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id){service.delete(user.id(),id);}
    @GetMapping("/{id}/aportes") public List<AporteMeta> contributions(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id){return service.contributions(user.id(),id);}
    @PostMapping("/{id}/aportes") @ResponseStatus(HttpStatus.CREATED) public void contribute(@AuthenticationPrincipal UsuarioPrincipal user,@PathVariable Long id,@Valid @RequestBody AporteRequest request){service.contribute(user.id(),id,request);}
}
