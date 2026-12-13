package com.finansmart.repository;

import com.finansmart.entity.DiagramaRequisito;
import com.finansmart.entity.DiagramaRequisitoId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagramaRequisitoRepository extends JpaRepository<DiagramaRequisito, DiagramaRequisitoId> {
}
