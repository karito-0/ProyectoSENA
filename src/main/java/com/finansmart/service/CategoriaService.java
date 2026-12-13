package com.finansmart.service;

import com.finansmart.dto.CategoriaRequest;
import com.finansmart.entity.Categoria;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.CategoriaRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {
    private final CategoriaRepository repository;
    public CategoriaService(CategoriaRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public List<Categoria> active(String tipo){return tipo==null?repository.findAllByActivaTrueOrderByNombreAsc():repository.findAllByTipoMovimientoAndActivaTrueOrderByNombreAsc(normalize(tipo));}
    @Transactional(readOnly=true) public List<Categoria> all(){return repository.findAll();}
    @Transactional public Categoria save(Long id,CategoriaRequest request){Categoria row=id==null?new Categoria():repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Categoría"));String tipo=normalize(request.tipoMovimiento());row.setNombre(request.nombre().trim());row.setTipoMovimiento(tipo);row.setDescripcion(request.descripcion());row.setColor(request.color().trim());row.setActiva(request.activa());return repository.save(row);}
    @Transactional public void delete(Long id){Categoria row=repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Categoría"));row.setActiva(false);repository.save(row);}
    private String normalize(String value){String v=value.trim().toUpperCase(Locale.ROOT);if(!v.equals("INGRESO")&&!v.equals("GASTO"))throw new IllegalArgumentException("Tipo de categoría inválido");return v;}
}
