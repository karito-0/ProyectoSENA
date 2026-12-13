package com.finansmart.service;

import com.finansmart.dto.CursoRequest;
import com.finansmart.entity.Curso;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.CursoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CursoService {
    private final CursoRepository repository;public CursoService(CursoRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public List<Curso> published(){return repository.findAllByEstadoPublicacionIgnoreCaseOrderByTituloAsc("PUBLICADO");}
    @Transactional(readOnly=true) public List<Curso> all(){return repository.findAll();}
    @Transactional public Curso save(Long id,CursoRequest request){Curso row=id==null?new Curso():repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Curso"));row.setTitulo(request.titulo().trim());row.setDescripcion(request.descripcion().trim());row.setNivel(request.nivel().trim());row.setDuracionMinutos(request.duracionMinutos()==null?0:request.duracionMinutos());row.setUriContenido(request.uriContenido().trim());row.setEstadoPublicacion(request.estadoPublicacion().trim().toUpperCase());return repository.save(row);}
    @Transactional public void delete(Long id){repository.delete(repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Curso")));}
}
