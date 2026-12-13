package com.finansmart.repository;

import com.finansmart.entity.SesionContexto;
import com.finansmart.entity.SesionContextoId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionContextoRepository extends JpaRepository<SesionContexto, SesionContextoId> {
}
