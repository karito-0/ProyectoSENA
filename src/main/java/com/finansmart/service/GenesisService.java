package com.finansmart.service;

import com.finansmart.entity.DocumentoGenesis;
import com.finansmart.repository.DocumentoGenesisRepository;
import java.util.List;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GenesisService {
    private final DocumentoGenesisRepository repository;public GenesisService(DocumentoGenesisRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public List<DocumentoGenesis> documents(){
        List<DocumentoGenesis> published=repository.findAllByEstadoIgnoreCaseOrderByTipoDocumentoAscTituloAsc("PUBLICADO");
        if(!published.isEmpty())return published;
        return List.of(document("Problemática","ANALISIS","docs/Problematica.md"),document("Requisitos funcionales","REQUISITOS","docs/RequisitosFuncionales.md"),document("Requisitos no funcionales","REQUISITOS","docs/RequisitosNoFuncionales.md"),document("Casos de uso","REQUISITOS","docs/CasosDeUso.md"),document("Modelo UML","MODELADO","docs/UML.md"),document("Diagrama entidad relación","DATOS","docs/DER.md"),document("Normalización","DATOS","docs/Normalizacion.md"),document("Diccionario de datos","DATOS","docs/DiccionarioDatos.md"),document("Referencias","REFERENCIAS","docs/Referencias.md"));
    }
    private DocumentoGenesis document(String title,String type,String uri){DocumentoGenesis row=new DocumentoGenesis();row.setTitulo(title);row.setTipoDocumento(type);row.setVersion("1.0");row.setUriFuente(uri);row.setActualizadoEn(LocalDateTime.now(ZoneOffset.UTC));row.setEstado("PUBLICADO");return row;}
}
