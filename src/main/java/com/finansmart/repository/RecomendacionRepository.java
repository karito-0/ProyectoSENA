package com.finansmart.repository;

import com.finansmart.entity.Recomendacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecomendacionRepository extends JpaRepository<Recomendacion, Long> {
    java.util.List<Recomendacion> findAllByUsuarioIdOrderByGeneradaEnDesc(Long usuarioId);
}
