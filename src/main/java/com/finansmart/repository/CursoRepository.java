package com.finansmart.repository;

import com.finansmart.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoRepository extends JpaRepository<Curso, Long> {
    java.util.List<Curso> findAllByEstadoPublicacionIgnoreCaseOrderByTituloAsc(String estadoPublicacion);
}
