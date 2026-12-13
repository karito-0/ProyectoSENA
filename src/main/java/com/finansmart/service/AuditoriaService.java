package com.finansmart.service;

import com.finansmart.entity.Auditoria;
import com.finansmart.exception.ResourceNotFoundException;
import com.finansmart.repository.AuditoriaRepository;
import com.finansmart.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditoriaService {
    private final AuditoriaRepository auditorias;private final UsuarioRepository usuarios;
    public AuditoriaService(AuditoriaRepository auditorias,UsuarioRepository usuarios){this.auditorias=auditorias;this.usuarios=usuarios;}
    @Transactional(readOnly=true) public List<Auditoria> list(){return auditorias.findAllByOrderByInstanteDesc();}
    @Transactional public Auditoria record(Long actorId,String action,String resource,String resourceId){if(actorId!=null&&!usuarios.existsById(actorId))throw new ResourceNotFoundException("Usuario actor");Auditoria row=new Auditoria();row.setActorUsuarioId(actorId);row.setAccion(action);row.setTipoRecurso(resource);row.setIdRecurso(resourceId);row.setInstante(LocalDateTime.now(ZoneOffset.UTC));row.setResultado("EXITO");row.setCorrelacionId(UUID.randomUUID().toString());return auditorias.save(row);}
}
