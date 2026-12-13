package com.finansmart.service;

import com.finansmart.dto.ConsejoRequest;
import com.finansmart.entity.Consejo;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.ConsejoRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsejoService {
    private final ConsejoRepository repository;public ConsejoService(ConsejoRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public List<Consejo> published(){LocalDate now=LocalDate.now();var finite=repository.findAllByEstadoPublicacionIgnoreCaseAndVigenciaDesdeLessThanEqualAndVigenciaHastaGreaterThanEqualOrderByVigenciaDesdeDesc("PUBLICADO",now,now);var open=repository.findAllByEstadoPublicacionIgnoreCaseAndVigenciaDesdeLessThanEqualAndVigenciaHastaIsNullOrderByVigenciaDesdeDesc("PUBLICADO",now);java.util.ArrayList<Consejo> all=new java.util.ArrayList<>(finite);all.addAll(open);return all;}
    @Transactional(readOnly=true) public List<Consejo> all(){return repository.findAll();}
    @Transactional public Consejo save(Long id,ConsejoRequest request){Consejo row=id==null?new Consejo():repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Consejo"));row.setTitulo(request.titulo().trim());row.setContenido(request.contenido().trim());row.setTema(request.tema().trim());row.setVigenciaDesde(request.vigenciaDesde());row.setVigenciaHasta(request.vigenciaHasta());row.setEstadoPublicacion(request.estadoPublicacion().trim().toUpperCase());return repository.save(row);}
    @Transactional public void delete(Long id){repository.delete(repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Consejo")));}
}
