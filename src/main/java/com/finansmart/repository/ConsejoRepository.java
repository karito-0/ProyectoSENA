package com.finansmart.repository;

import com.finansmart.entity.Consejo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsejoRepository extends JpaRepository<Consejo, Long> {
    java.util.List<Consejo> findAllByEstadoPublicacionIgnoreCaseAndVigenciaDesdeLessThanEqualAndVigenciaHastaGreaterThanEqualOrderByVigenciaDesdeDesc(String estado, java.time.LocalDate hoy, java.time.LocalDate hoy2);
    java.util.List<Consejo> findAllByEstadoPublicacionIgnoreCaseAndVigenciaDesdeLessThanEqualAndVigenciaHastaIsNullOrderByVigenciaDesdeDesc(String estado, java.time.LocalDate hoy);
}
