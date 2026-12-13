package com.finansmart.controller;

import com.finansmart.entity.DocumentoGenesis;
import com.finansmart.service.GenesisService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/genesis")
public class GenesisController {
    private final GenesisService service;public GenesisController(GenesisService service){this.service=service;}
    @GetMapping("/documentos") public List<DocumentoGenesis> documents(){return service.documents();}
}
