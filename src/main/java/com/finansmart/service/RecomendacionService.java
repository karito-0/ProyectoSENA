package com.finansmart.service;

import com.finansmart.entity.Recomendacion;
import com.finansmart.repository.RecomendacionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecomendacionService {
    private final RecomendacionRepository repository;public RecomendacionService(RecomendacionRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public List<Recomendacion> listFor(Long userId){return repository.findAllByUsuarioIdOrderByGeneradaEnDesc(userId);}
}
